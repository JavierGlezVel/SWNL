@file:OptIn(com.russhwolf.settings.ExperimentalSettingsImplementation::class)
package com.app.swnl.core.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.russhwolf.settings.KeychainSettings

@Composable
actual fun rememberSecureAuthStorage(): SecureAuthStorage = remember { IosAuthStorage() }
actual fun localSupabaseUrl() = "http://localhost:54321"

private class IosAuthStorage : SecureAuthStorage {
    private val settings = KeychainSettings(service = "com.app.swnl.auth")
    override fun read(): String? = settings.getStringOrNull("session")
    override fun write(value: String) { settings.putString("session", value) }
    override fun clear() { settings.remove("session") }
}
