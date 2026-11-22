package com.app.swnl.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.swnl.core.auth.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AuthPage { LOGIN, REGISTER, CONFIRM, FORGOT, NEW_PASSWORD }
data class AuthFormState(
    val page: AuthPage = AuthPage.LOGIN,
    val email: String = "",
    val password: String = "",
    val confirmation: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmationError: String? = null,
    val message: String? = null,
    val busy: Boolean = false,
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    val session = repository.session
    private val mutableForm = MutableStateFlow(AuthFormState())
    val form = mutableForm.asStateFlow()
    private var action: Job? = null
    init {
        retrySession()
        viewModelScope.launch { repository.observeSession() }
        viewModelScope.launch {
            AuthLinks.incoming.collect { url ->
                action?.join()
                val link = parseAuthLink(url)
                if (link == null) mutableForm.value = form.value.copy(password = "", confirmation = "", message = "El enlace no es válido. Solicita uno nuevo.")
                else runAction {
                    repository.openLink(link)
                    mutableForm.value = AuthFormState(page = if (link.recovery) AuthPage.NEW_PASSWORD else AuthPage.LOGIN)
                }
            }
        }
    }
    fun email(value: String) { if (!form.value.busy) mutableForm.value = form.value.copy(email = value, emailError = null, message = null) }
    fun password(value: String) { if (!form.value.busy) mutableForm.value = form.value.copy(password = value, passwordError = null, message = null) }
    fun confirmation(value: String) { if (!form.value.busy) mutableForm.value = form.value.copy(confirmation = value, confirmationError = null) }
    fun page(page: AuthPage) {
        if (!form.value.busy) mutableForm.value = AuthFormState(page = page, email = form.value.email)
    }
    fun retrySession() = runAction { repository.restore() }
    fun signOut() = runAction { repository.signOut(); mutableForm.value = AuthFormState() }
    fun cancelRecovery() = runAction { repository.cancelRecovery(); mutableForm.value = AuthFormState() }
    fun resend() = runAction { repository.resend(form.value.email.trim()); mutableForm.value = form.value.copy(message = "Revisa tu correo para confirmar la cuenta.") }
    fun submit() {
        if (form.value.busy) return
        val state = form.value
        val creating = state.page == AuthPage.REGISTER || state.page == AuthPage.NEW_PASSWORD
        val needsPassword = state.page != AuthPage.FORGOT
        val emailError = if (state.page == AuthPage.NEW_PASSWORD) null else AuthValidation.email(state.email)
        val passwordError = if (needsPassword) AuthValidation.password(state.password, creating) else null
        val confirmationError = if (creating) AuthValidation.confirmation(state.password, state.confirmation) else null
        mutableForm.value = state.copy(emailError = emailError, passwordError = passwordError, confirmationError = confirmationError, message = null)
        if (emailError != null || passwordError != null || confirmationError != null) return
        runAction {
            when (state.page) {
                AuthPage.LOGIN -> { repository.signIn(state.email.trim(), state.password); mutableForm.value = AuthFormState() }
                AuthPage.REGISTER -> {
                    repository.signUp(state.email.trim(), state.password)
                    mutableForm.value = AuthFormState(page = AuthPage.CONFIRM, email = state.email.trim())
                }
                AuthPage.FORGOT -> {
                    repository.requestReset(state.email.trim())
                    mutableForm.value = AuthFormState(page = AuthPage.FORGOT, email = state.email, message = "Si existe una cuenta, recibirás instrucciones para recuperar tu contraseña.")
                }
                AuthPage.NEW_PASSWORD -> {
                    repository.updatePassword(state.password)
                    mutableForm.value = AuthFormState(message = "Contraseña actualizada. Ya puedes iniciar sesión.")
                }
                AuthPage.CONFIRM -> Unit
            }
        }
    }
    private fun runAction(block: suspend () -> Unit) {
        if (form.value.busy) return
        mutableForm.value = form.value.copy(busy = true, message = null)
        action = viewModelScope.launch {
            try { block() }
            catch (error: CancellationException) { throw error }
            catch (error: Exception) { mutableForm.value = form.value.copy(message = (error as? AuthFailure)?.userMessage ?: "No se ha podido completar la operación. Inténtalo de nuevo.") }
            finally { mutableForm.value = form.value.copy(busy = false) }
        }
    }
}
