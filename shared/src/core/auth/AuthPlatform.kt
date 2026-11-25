package com.app.swnl.core.auth

import androidx.compose.runtime.Composable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

interface SecureAuthStorage {

    fun read(): String?

    fun write(value: String)

    fun clear()
}

@Composable
expect fun rememberSecureAuthStorage(): SecureAuthStorage

@Composable
expect fun rememberProfileStorageFactory():
            (String) -> SecureAuthStorage

expect fun localSupabaseUrl(): String

object AuthLinks {

    private val inbox =
        Channel<String>(capacity = 4)

    val incoming =
        inbox.receiveAsFlow()

    fun receive(url: String) {

        inbox.trySend(url)
    }
}