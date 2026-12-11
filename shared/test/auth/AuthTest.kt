@file:OptIn(
    kotlinx.coroutines.ExperimentalCoroutinesApi::class
)

package com.app.swnl.auth

import androidx.lifecycle.ViewModelStore
import com.app.swnl.core.auth.*
import com.app.swnl.feature.auth.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import kotlin.test.*

private const val TEST_USER_ID =
    "11111111-1111-1111-1111-111111111111"

class AuthTest {

    @Test
    fun `email is trimmed but password whitespace is significant`() {

        assertNull(
            AuthValidation.email("  runner@example.com  ")
        )

        assertNotNull(
            AuthValidation.email("runner @example.com")
        )

        assertNotNull(
            AuthValidation.email("runner@")
        )

        assertNull(
            AuthValidation.password(" 123456 ", true)
        )

        assertNotNull(
            AuthValidation.confirmation(
                "password ",
                "password"
            )
        )
    }

    @Test
    fun `login accepts old shorter passwords but signup does not`() {

        assertNull(
            AuthValidation.password("short", false)
        )

        assertNotNull(
            AuthValidation.password("short", true)
        )

        assertNotNull(
            AuthValidation.password("", false)
        )
    }

    @Test
    fun `only expected single use link structure is accepted`() {

        val token = "a".repeat(64)

        assertTrue(
            parseAuthLink(
                "swnl://auth/confirm?type=recovery&token_hash=$token"
            )!!.recovery
        )

        assertFalse(
            parseAuthLink(
                "swnl://auth/confirm?type=signup&token_hash=$token"
            )!!.recovery
        )

        for (
        url in listOf(
            "https://auth/confirm?type=recovery&token_hash=$token",
            "swnl://other/confirm?type=recovery&token_hash=$token",
            "swnl://auth/other?type=recovery&token_hash=$token",
            "swnl://auth/confirm?type=signup&type=recovery&token_hash=$token",
            "swnl://auth/confirm?type=recovery&token_hash=bad",
            "swnl://auth/confirm?type=invite&token_hash=$token"
        )
        ) {

            assertNull(
                parseAuthLink(url),
                url
            )
        }
    }

    private fun scenario(
        test: suspend TestScope.(
            AuthViewModel,
            FakeAuth
        ) -> Unit
    ) = runTest {

        Dispatchers.setMain(
            StandardTestDispatcher(testScheduler)
        )

        val store = ViewModelStore()

        try {

            val repository = FakeAuth()

            val model = AuthViewModel(repository)

            store.put("auth", model)

            runCurrent()

            test(model, repository)

        } finally {

            store.clear()

            Dispatchers.resetMain()
        }
    }

    @Test
    fun `invalid forms never call provider`() = scenario { model, repo ->

        model.submit()
        runCurrent()

        assertNotNull(model.form.value.emailError)
        assertNotNull(model.form.value.passwordError)

        model.page(AuthPage.REGISTER)

        model.email("runner@example.com")
        model.password("password1")
        model.confirmation("different")

        model.submit()
        runCurrent()

        assertNotNull(model.form.value.confirmationError)
        assertEquals(0, repo.calls)
    }

    @Test
    fun `duplicate submit and navigation while waiting cannot create stale success`() =
        scenario { model, repo ->

            repo.wait = CompletableDeferred()

            model.email(" runner@example.com ")
            model.password(" password ")

            model.submit()
            model.submit()
            model.page(AuthPage.REGISTER)

            runCurrent()

            assertEquals(1, repo.calls)

            assertEquals(
                AuthPage.LOGIN,
                model.form.value.page
            )

            assertEquals(
                "runner@example.com",
                repo.lastEmail
            )

            assertEquals(
                " password ",
                repo.lastPassword
            )

            repo.wait!!.complete(Unit)

            runCurrent()

            val session =
                assertIs<AuthSession.SignedIn>(
                    model.session.value
                )

            assertEquals(
                TEST_USER_ID,
                session.userId
            )

            assertEquals(
                "",
                model.form.value.password
            )
        }

    @Test
    fun `failed login preserves inputs and never grants access`() =
        scenario { model, repo ->

            repo.failure =
                AuthFailure(
                    "Correo o contraseña incorrectos."
                )

            model.email("runner@example.com")
            model.password("wrongpass")

            model.submit()
            runCurrent()

            assertEquals(
                AuthSession.SignedOut,
                model.session.value
            )

            assertEquals(
                "wrongpass",
                model.form.value.password
            )

            assertFalse(model.form.value.busy)

            assertEquals(
                repo.failure!!.userMessage,
                model.form.value.message
            )
        }

    @Test
    fun `registration waits for confirmation and clears passwords`() =
        scenario { model, _ ->

            model.page(AuthPage.REGISTER)

            model.email("runner@example.com")
            model.password("password1")
            model.confirmation("password1")

            model.submit()
            runCurrent()

            assertEquals(
                AuthPage.CONFIRM,
                model.form.value.page
            )

            assertEquals(
                AuthSession.SignedOut,
                model.session.value
            )

            assertEquals(
                "",
                model.form.value.password
            )

            assertEquals(
                "",
                model.form.value.confirmation
            )
        }

    @Test
    fun `leaving form clears secrets`() =
        scenario { model, _ ->

            model.password("password1")
            model.confirmation("password1")

            model.page(AuthPage.FORGOT)

            assertEquals(
                "",
                model.form.value.password
            )

            assertEquals(
                "",
                model.form.value.confirmation
            )
        }

    @Test
    fun `reset request has neutral response`() =
        scenario { model, _ ->

            model.page(AuthPage.FORGOT)

            model.email("runner@example.com")

            model.submit()
            runCurrent()

            assertEquals(
                AuthSession.SignedOut,
                model.session.value
            )

            assertTrue(
                model.form.value.message!!
                    .startsWith("Si existe una cuenta")
            )
        }

    @Test
    fun `recovery link never opens home and new password returns to login`() =
        scenario { model, _ ->

            AuthLinks.receive(
                "swnl://auth/confirm?type=recovery&token_hash=${"a".repeat(64)}"
            )

            runCurrent()

            assertEquals(
                AuthSession.Recovery,
                model.session.value
            )

            assertEquals(
                AuthPage.NEW_PASSWORD,
                model.form.value.page
            )

            model.password("newpassword")
            model.confirmation("newpassword")

            model.submit()
            runCurrent()

            assertEquals(
                AuthSession.SignedOut,
                model.session.value
            )

            assertEquals(
                AuthPage.LOGIN,
                model.form.value.page
            )

            assertEquals(
                "",
                model.form.value.password
            )
        }

    @Test
    fun `invalid link cannot replace active recovery form`() =
        scenario { model, _ ->

            AuthLinks.receive(
                "swnl://auth/confirm?type=recovery&token_hash=${"a".repeat(64)}"
            )

            runCurrent()

            model.password("secretpassword")

            AuthLinks.receive(
                "swnl://auth/confirm?type=recovery&token_hash=invalid"
            )

            runCurrent()

            assertEquals(
                AuthSession.Recovery,
                model.session.value
            )

            assertEquals(
                AuthPage.NEW_PASSWORD,
                model.form.value.page
            )

            assertEquals(
                "",
                model.form.value.password
            )

            assertTrue(
                model.form.value.message!!
                    .contains("no es válido")
            )
        }

    @Test
    fun `cold start link waits for session restoration`() =
        scenario { model, repo ->

            repo.restoreWait =
                CompletableDeferred()

            model.retrySession()
            runCurrent()

            AuthLinks.receive(
                "swnl://auth/confirm?type=recovery&token_hash=${"a".repeat(64)}"
            )

            runCurrent()

            assertEquals(0, repo.links)

            repo.restoreWait!!.complete(Unit)

            runCurrent()

            assertEquals(1, repo.links)

            assertEquals(
                AuthSession.Recovery,
                model.session.value
            )
        }

    @Test
    fun `signout clears form and session`() =
        scenario { model, repo ->

            repo.session.value =
                AuthSession.SignedIn(
                    email = "runner@example.com",
                    userId = TEST_USER_ID
                )

            model.signOut()
            runCurrent()

            assertEquals(
                AuthSession.SignedOut,
                model.session.value
            )

            assertEquals(
                AuthFormState(),
                model.form.value
            )
        }

    @Test
    fun `restore failure remains distinct from signed out`() =
        scenario { model, repo ->

            repo.restoreFails = true

            model.retrySession()
            runCurrent()

            assertEquals(
                AuthSession.CheckFailed,
                model.session.value
            )

            assertFalse(model.form.value.busy)
        }
}

private class FakeAuth : AuthRepository {

    override val session =
        MutableStateFlow<AuthSession>(
            AuthSession.Checking
        )

    var calls = 0

    var lastEmail = ""

    var lastPassword = ""

    var failure: AuthFailure? = null

    var wait: CompletableDeferred<Unit>? = null

    var restoreFails = false

    var restoreWait:
            CompletableDeferred<Unit>? = null

    var links = 0

    override suspend fun observeSession() =
        awaitCancellation()

    override suspend fun restore() {

        restoreWait?.await()

        session.value = if (restoreFails) {

            AuthSession.CheckFailed

        } else {

            AuthSession.SignedOut
        }

        if (restoreFails) {

            throw AuthFailure("Sin conexión")
        }
    }

    override suspend fun signIn(
        email: String,
        password: String
    ) {

        calls++

        lastEmail = email
        lastPassword = password

        wait?.await()

        failure?.let { throw it }

        session.value =
            AuthSession.SignedIn(
                email = email,
                userId = TEST_USER_ID
            )
    }

    override suspend fun signUp(
        email: String,
        password: String
    ) {

        calls++
    }

    override suspend fun resend(email: String) {

        calls++
    }

    override suspend fun requestReset(email: String) {

        calls++
    }

    override suspend fun openLink(link: AuthLink) {

        links++

        session.value = if (link.recovery) {

            AuthSession.Recovery

        } else {

            AuthSession.SignedIn(
                email = "runner@example.com",
                userId = TEST_USER_ID
            )
        }
    }

    override suspend fun updatePassword(
        password: String
    ) {

        session.value =
            AuthSession.SignedOut
    }

    override suspend fun signOut() {

        session.value =
            AuthSession.SignedOut
    }

    override suspend fun cancelRecovery() {

        session.value =
            AuthSession.SignedOut
    }
}