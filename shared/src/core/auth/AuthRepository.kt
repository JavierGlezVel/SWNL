package com.app.swnl.core.auth

import kotlinx.coroutines.flow.StateFlow

sealed interface AuthSession {

    data object Checking : AuthSession

    data object SignedOut : AuthSession

    data class SignedIn(
        val email: String,
        val userId: String
    ) : AuthSession

    data object Recovery : AuthSession

    data object CheckFailed : AuthSession
}

interface AuthRepository {

    val session: StateFlow<AuthSession>

    suspend fun observeSession()

    suspend fun restore()

    suspend fun signIn(
        email: String,
        password: String
    )

    suspend fun signUp(
        email: String,
        password: String
    )

    suspend fun resend(email: String)

    suspend fun requestReset(email: String)

    suspend fun openLink(link: AuthLink)

    suspend fun updatePassword(password: String)

    suspend fun signOut()

    suspend fun cancelRecovery()
}

class AuthFailure(
    val userMessage: String
) : Exception(userMessage)

class AuthLink(
    val tokenHash: String,
    val recovery: Boolean
)

object AuthValidation {

    fun email(value: String): String? {

        val email = value.trim()

        return if (email.isBlank()) {

            "Introduce tu correo."

        } else if (
            !Regex(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
            ).matches(email)
        ) {

            "Revisa el formato del correo."

        } else {

            null
        }
    }

    fun password(
        value: String,
        creating: Boolean
    ): String? = when {

        value.isEmpty() ->
            "Introduce tu contraseña."

        creating && value.length < 8 ->
            "Usa al menos 8 caracteres."

        else -> null
    }

    fun confirmation(
        password: String,
        confirmation: String
    ): String? {

        return if (password != confirmation) {

            "Las contraseñas no coinciden."

        } else {

            null
        }
    }
}