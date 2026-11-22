package com.app.swnl.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** IDE-only gallery: not a login screen and not part of the application's navigation. */
@Preview
@Composable
fun SwnlFormPreview() {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    SwnlTheme {
        Surface {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text("Formularios", style = MaterialTheme.typography.headlineLarge)
                SwnlTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Correo electrónico",
                    placeholder = "nombre@ejemplo.com",
                    helperText = "Introduce tu correo electrónico.",
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                        autoCorrectEnabled = false,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                SwnlPasswordField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                )
                SwnlTextField(
                    value = "",
                    onValueChange = {},
                    label = "Nombre",
                    errorText = "Escribe tu nombre.",
                    modifier = Modifier.fillMaxWidth(),
                )
                SwnlTextField(
                    value = "Campo deshabilitado",
                    onValueChange = {},
                    label = "Ejemplo",
                    enabled = false,
                    modifier = Modifier.fillMaxWidth(),
                )
                SwnlPrimaryButton("Continuar", {}, Modifier.fillMaxWidth())
                SwnlPrimaryButton("Continuar", {}, Modifier.fillMaxWidth(), enabled = false)
                SwnlPrimaryButton("Continuar", {}, Modifier.fillMaxWidth(), isLoading = true)
                SwnlSecondaryButton("Volver", {}, Modifier.fillMaxWidth())
            }
        }
    }
}
