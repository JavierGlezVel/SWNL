package com.app.swnl.core.auth

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.AtomicFile
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

@Composable
actual fun rememberSecureAuthStorage(): SecureAuthStorage {
    val context = LocalContext.current.applicationContext

    return remember(context) {
        AndroidAuthStorage(context)
    }
}

@Composable
actual fun rememberProfileStorageFactory():
            (String) -> SecureAuthStorage {

    val context = LocalContext.current.applicationContext

    return remember(context) {
        { storageName: String ->
            AndroidAuthStorage(
                context = context,
                storageName = storageName,
                alias = "swnl.$storageName"
            )
        }
    }
}

actual fun localSupabaseUrl(): String {
    return "http://127.0.0.1:54321"
}

private class AndroidAuthStorage(
    context: Context,
    storageName: String = "auth-session",
    private val alias: String = "swnl.auth.session"
) : SecureAuthStorage {

    private val file = File(
        context.noBackupFilesDir,
        storageName
    )

    private fun key(): SecretKey {

        val store = KeyStore.getInstance(
            "AndroidKeyStore"
        ).apply {
            load(null)
        }

        val existingKey = store.getKey(
            alias,
            null
        ) as? SecretKey

        if (existingKey != null) {
            return existingKey
        }

        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )

        generator.init(
            KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or
                        KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(
                    KeyProperties.BLOCK_MODE_GCM
                )
                .setEncryptionPaddings(
                    KeyProperties.ENCRYPTION_PADDING_NONE
                )
                .build()
        )

        return generator.generateKey()
    }

    override fun read(): String? {

        if (!file.exists()) {
            return null
        }

        val parts = file.readText().split(
            ":",
            limit = 2
        )

        val cipher = Cipher.getInstance(
            "AES/GCM/NoPadding"
        )

        cipher.init(
            Cipher.DECRYPT_MODE,
            key(),
            GCMParameterSpec(
                128,
                Base64.decode(
                    parts[0],
                    Base64.NO_WRAP
                )
            )
        )

        return cipher.doFinal(
            Base64.decode(
                parts[1],
                Base64.NO_WRAP
            )
        ).decodeToString()
    }

    override fun write(value: String) {

        val cipher = Cipher.getInstance(
            "AES/GCM/NoPadding"
        )

        cipher.init(
            Cipher.ENCRYPT_MODE,
            key()
        )

        val encrypted = Base64.encodeToString(
            cipher.iv,
            Base64.NO_WRAP
        ) + ":" + Base64.encodeToString(
            cipher.doFinal(
                value.encodeToByteArray()
            ),
            Base64.NO_WRAP
        )

        val atomic = AtomicFile(file)
        val stream = atomic.startWrite()

        try {

            stream.write(
                encrypted.encodeToByteArray()
            )

            atomic.finishWrite(stream)

        } catch (error: Exception) {

            atomic.failWrite(stream)
            throw error
        }
    }

    override fun clear() {

        if (file.exists()) {
            check(file.delete())
        }
    }
}