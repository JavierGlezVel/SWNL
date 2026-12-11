package com.app.swnl.core.auth

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.MemorySessionManager
import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.exception.NoSessionFoundException
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.user.UserSession
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.logging.LogLevel
import io.ktor.http.Url
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json

fun parseAuthLink(value: String): AuthLink? = runCatching {

    val url = Url(value)

    if (
        url.protocol.name != "swnl" ||
        url.host != "auth" ||
        url.encodedPath != "/confirm"
    ) return null

    val type = url.parameters
        .getAll("type")
        ?.singleOrNull()
        ?: return null

    if (
        type != "signup" &&
        type != "recovery"
    ) return null

    val token = url.parameters
        .getAll("token_hash")
        ?.singleOrNull()
        ?: return null

    if (
        !Regex("[a-fA-F0-9]{32,256}")
            .matches(token)
    ) return null

    AuthLink(
        token,
        type == "recovery"
    )

}.getOrNull()

private class SecureSessionManager(
    private val storage: SecureAuthStorage
) : SessionManager {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    override suspend fun saveSession(
        session: UserSession
    ) = storage.write(
        json.encodeToString(
            UserSession.serializer(),
            session
        )
    )

    override suspend fun loadSession(): UserSession =
        storage.read()?.let {

            json.decodeFromString(
                UserSession.serializer(),
                it
            )

        } ?: throw NoSessionFoundException()

    override suspend fun deleteSession() =
        storage.clear()
}

class SupabaseAuthRepository(
    storage: SecureAuthStorage
) : AuthRepository {

    private val mutableSession =
        MutableStateFlow<AuthSession>(
            AuthSession.Checking
        )

    override val session =
        mutableSession.asStateFlow()

    private val manager =
        SecureSessionManager(storage)

    private val configured
        get() =
            SupabaseConfiguration.publicKey.isNotBlank()

    private fun client(
        persistent: Boolean
    ) = createSupabaseClient(

        SupabaseConfiguration.url,

        SupabaseConfiguration.publicKey
            .ifBlank { "not-configured" }

    ) {

        defaultLogLevel = LogLevel.NONE

        install(Auth) {

            autoLoadFromStorage = false

            autoSaveToStorage = persistent

            sessionManager = if (persistent) {

                manager

            } else {

                MemorySessionManager()
            }
        }
    }

    private val main by lazy {
        client(true)
    }

    private val recovery by lazy {
        client(false)
    }

    private suspend fun operation(
        block: suspend () -> Unit
    ) {

        if (!configured) {

            throw AuthFailure(
                "Supabase todavía no está configurado. Consulta docs/desarrollo/supabase-local.md."
            )
        }

        try {

            block()

        } catch (error: CancellationException) {

            throw error

        } catch (error: AuthFailure) {

            throw error

        } catch (error: AuthRestException) {

            val message = when (error.error) {

                "invalid_credentials" ->
                    "Correo o contraseña incorrectos."

                "email_not_confirmed" ->
                    "Confirma tu correo antes de iniciar sesión."

                "otp_expired" ->
                    "El enlace ha caducado o ya se ha utilizado. Solicita otro."

                "over_email_send_rate_limit",
                "over_request_rate_limit" ->
                    "Espera un momento antes de volver a intentarlo."

                "weak_password" ->
                    "La contraseña no cumple la política del servidor. Usa al menos 8 caracteres."

                else ->
                    "No se ha podido completar la operación. Revisa los datos e inténtalo de nuevo."
            }

            throw AuthFailure(message)

        } catch (error: Exception) {

            throw AuthFailure(
                "No se ha podido conectar o guardar la sesión. Comprueba la conexión e inténtalo de nuevo."
            )
        }
    }

    private suspend fun signedIn() {

        val user =
            main.auth.retrieveUserForCurrentSession()

        mutableSession.value =
            AuthSession.SignedIn(
                email = user.email.orEmpty(),
                userId = user.id
            )
    }

    override suspend fun observeSession() {

        if (!configured) return

        try {

            main.auth.sessionStatus.collect { status ->

                if (
                    mutableSession.value is AuthSession.SignedIn
                ) {

                    when (status) {

                        is SessionStatus.NotAuthenticated ->

                            mutableSession.value =
                                AuthSession.SignedOut

                        is SessionStatus.RefreshFailure ->

                            mutableSession.value =
                                AuthSession.CheckFailed

                        else -> Unit
                    }
                }
            }

        } finally {

            withContext(NonCancellable) {

                main.close()
                recovery.close()
            }
        }
    }

    override suspend fun restore() {

        mutableSession.value =
            AuthSession.Checking

        if (!configured) {

            mutableSession.value =
                AuthSession.SignedOut

            return
        }

        try {

            operation {

                main.auth.awaitInitialization()

                val stored = try {

                    manager.loadSession()

                } catch (_: NoSessionFoundException) {

                    null
                }

                if (stored == null) {

                    mutableSession.value =
                        AuthSession.SignedOut

                } else {

                    try {

                        val renewed =
                            main.auth.refreshSession(
                                stored.refreshToken
                            )

                        main.auth.importSession(renewed)

                        signedIn()

                    } catch (error: AuthRestException) {

                        if (
                            error.error in setOf(
                                "refresh_token_not_found",
                                "refresh_token_already_used",
                                "session_not_found",
                                "user_not_found"
                            )
                        ) {

                            main.auth.clearSession()

                            mutableSession.value =
                                AuthSession.SignedOut

                        } else {

                            throw error
                        }
                    }
                }
            }

        } catch (error: CancellationException) {

            throw error

        } catch (error: Exception) {

            mutableSession.value =
                AuthSession.CheckFailed

            throw error
        }
    }

    override suspend fun signIn(
        email: String,
        password: String
    ) = operation {

        main.auth.signInWith(Email) {

            this.email = email
            this.password = password
        }

        signedIn()
    }

    override suspend fun signUp(
        email: String,
        password: String
    ) = operation {

        main.auth.signUpWith(Email) {

            this.email = email
            this.password = password
        }

        if (
            main.auth.currentSessionOrNull() != null
        ) {

            signedIn()
        }
    }

    override suspend fun resend(
        email: String
    ) = operation {

        main.auth.resendEmail(
            OtpType.Email.SIGNUP,
            email
        )
    }

    override suspend fun requestReset(
        email: String
    ) = operation {

        main.auth.resetPasswordForEmail(email)
    }

    override suspend fun openLink(
        link: AuthLink
    ) = operation {

        if (link.recovery) {

            recovery.auth.clearSession()

            recovery.auth.verifyEmailOtp(
                OtpType.Email.RECOVERY,
                tokenHash = link.tokenHash
            )

            recovery.auth.retrieveUserForCurrentSession()

            mutableSession.value =
                AuthSession.Recovery

        } else {

            main.auth.verifyEmailOtp(
                OtpType.Email.SIGNUP,
                tokenHash = link.tokenHash
            )

            signedIn()
        }
    }

    override suspend fun updatePassword(
        password: String
    ) = operation {

        check(
            mutableSession.value ==
                    AuthSession.Recovery
        )

        recovery.auth.updateUser {

            this.password = password
        }

        recovery.auth.clearSession()

        main.auth.clearSession()

        mutableSession.value =
            AuthSession.SignedOut
    }

    override suspend fun cancelRecovery() {

        recovery.auth.clearSession()

        main.auth.clearSession()

        mutableSession.value =
            AuthSession.SignedOut
    }

    override suspend fun signOut() = operation {

        main.auth.signOut()

        mutableSession.value =
            AuthSession.SignedOut
    }
}