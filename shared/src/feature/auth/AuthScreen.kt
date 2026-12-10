package com.app.swnl.feature.auth

import com.app.swnl.core.design.SwnlTextButton as TextButton

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.app.swnl.core.auth.AuthSession
import com.app.swnl.core.designsystem.*

@Composable
fun AuthScreen(state: AuthFormState, session: AuthSession, model: AuthViewModel) {
    Box(Modifier.fillMaxSize().safeDrawingPadding().imePadding(), contentAlignment = Alignment.Center) {
        Column(
            Modifier.widthIn(max = 480.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("SWNL", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
            when (session) {
                AuthSession.Checking -> { CircularProgressIndicator(); Text("Comprobando sesión…") }
                AuthSession.CheckFailed -> {
                    Text("No hemos podido comprobar tu sesión", style = MaterialTheme.typography.headlineSmall)
                    Text("Tu sesión guardada se conserva. Comprueba la conexión y vuelve a intentarlo.")
                    SwnlPrimaryButton("Reintentar", model::retrySession, isLoading = state.busy)
                }
                else -> {
                    val title = when (state.page) {
                        AuthPage.LOGIN -> "Iniciar sesión"
                        AuthPage.REGISTER -> "Crear cuenta"
                        AuthPage.CONFIRM -> "Confirma tu correo"
                        AuthPage.FORGOT -> "Recuperar contraseña"
                        AuthPage.NEW_PASSWORD -> "Nueva contraseña"
                    }
                    Text(title, style = MaterialTheme.typography.headlineMedium)
                    Text(when (state.page) {
                        AuthPage.LOGIN -> "Tu diario deportivo empieza aquí."
                        AuthPage.REGISTER -> "Crea tu cuenta para empezar a registrar tu actividad."
                        AuthPage.CONFIRM -> "Revisa el correo enviado a ${state.email} y abre el enlace en este dispositivo."
                        AuthPage.FORGOT -> "Te enviaremos un enlace para elegir una contraseña nueva."
                        AuthPage.NEW_PASSWORD -> "Elige una contraseña de al menos 8 caracteres."
                    })
                    if (state.page != AuthPage.CONFIRM) {
                        if (state.page != AuthPage.NEW_PASSWORD) SwnlTextField(
                            state.email, model::email, "Correo electrónico", Modifier.fillMaxWidth(),
                            errorText = state.emailError, enabled = !state.busy,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, autoCorrectEnabled = false),
                        )
                        if (state.page != AuthPage.FORGOT) SwnlPasswordField(
                            state.password, model::password, Modifier.fillMaxWidth(),
                            errorText = state.passwordError, enabled = !state.busy,
                            helperText = if (state.page == AuthPage.REGISTER) "Al menos 8 caracteres" else null,
                        )
                        if (state.page == AuthPage.REGISTER || state.page == AuthPage.NEW_PASSWORD) SwnlPasswordField(
                            state.confirmation, model::confirmation, Modifier.fillMaxWidth(), label = "Repetir contraseña",
                            errorText = state.confirmationError, enabled = !state.busy,
                        )
                        SwnlPrimaryButton(
                            if (state.page == AuthPage.FORGOT) "Enviar enlace" else if (state.page == AuthPage.NEW_PASSWORD) "Guardar contraseña" else title,
                            model::submit, Modifier.fillMaxWidth(), isLoading = state.busy,
                        )
                    } else SwnlPrimaryButton("Reenviar correo", model::resend, Modifier.fillMaxWidth(), isLoading = state.busy)
                    if (state.page == AuthPage.LOGIN) {
                        SwnlSecondaryButton("Crear cuenta", { model.page(AuthPage.REGISTER) }, Modifier.fillMaxWidth(), enabled = !state.busy)
                        TextButton({ model.page(AuthPage.FORGOT) }, enabled = !state.busy) { Text("He olvidado mi contraseña") }
                    } else TextButton(
                        { if (session == AuthSession.Recovery) model.cancelRecovery() else model.page(AuthPage.LOGIN) },
                        enabled = !state.busy,
                    ) { Text("Volver al acceso") }
                }
            }
            state.message?.let {
                Text(it, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
