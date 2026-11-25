@file:OptIn(
    com.russhwolf.settings.ExperimentalSettingsImplementation::class
)

package com.app.swnl.core.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.russhwolf.settings.KeychainSettings

@Composable
actual fun rememberSecureAuthStorage(): SecureAuthStorage {

    return remember {

        IosAuthStorage()
    }
}

@Composable
actual fun rememberProfileStorageFactory():
            (String) -> SecureAuthStorage {

    return remember {

        { storageName: String ->

            IosAuthStorage(
                service = "com.app.swnl.$storageName",
                item = "profile"
            )
        }
    }
}

actual fun localSupabaseUrl() =
    "http://localhost:54321"

private class IosAuthStorage(
    service: String = "com.app.swnl.auth",
    private val item: String = "session"
) : SecureAuthStorage {

    private val settings =
        KeychainSettings(
            service = service
        )

    override fun read(): String? {

        return settings.getStringOrNull(item)
    }

    override fun write(value: String) {

        settings.putString(
            item,
            value
        )
    }

    override fun clear() {
        settings.remove(item)
    }
}