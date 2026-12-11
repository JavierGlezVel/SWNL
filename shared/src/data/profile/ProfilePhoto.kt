package com.app.swnl.data.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Photos are private, local files, separate from the secure authentication storage. */
interface ProfilePhotoStore {
    fun read(): ByteArray?
    fun write(bytes: ByteArray)
    fun delete()
}

fun profilePhotoFileName(userId: String): String {
    val id = userId.lowercase()
    require(Regex("[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}").matches(id))
    return "profile-photo-$id.jpg"
}

const val MAX_PROFILE_PHOTO_BYTES = 20 * 1024 * 1024

@Composable
expect fun rememberProfilePhotoStore(userId: String): ProfilePhotoStore

/** Null is cancellation: keep the previous photo. Images are resized before returning. */
@Composable
expect fun rememberProfilePhotoPicker(onResult: (Result<ByteArray?>) -> Unit): () -> Unit

expect fun decodeProfilePhoto(bytes: ByteArray): ImageBitmap

data class ProfilePhotoState(
    val bytes: ByteArray? = null,
    val busy: Boolean = true,
    val error: String? = null,
)

class ProfilePhotoModel(
    private val store: ProfilePhotoStore,
    private val scope: CoroutineScope,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val validate: (ByteArray) -> Unit = { decodeProfilePhoto(it) },
) {
    private val mutableState = MutableStateFlow(ProfilePhotoState())
    val state = mutableState.asStateFlow()

    fun load() = runOperation("No se ha podido cargar tu foto. Puedes elegir otra o quitarla.") {
        store.read()?.also { validate(it) }
    }

    fun beginSelection(): Boolean {
        if (state.value.busy) return false
        mutableState.value = state.value.copy(busy = true, error = null)
        return true
    }

    fun selected(result: Result<ByteArray?>) {
        if (result.isFailure) {
            mutableState.value = state.value.copy(busy = false, error = "No se ha podido abrir la imagen. Prueba con otra foto.")
            return
        }
        val bytes = result.getOrNull()
        if (bytes == null) {
            mutableState.value = state.value.copy(busy = false)
            return
        }
        runOperation("No se ha podido guardar la foto. Inténtalo de nuevo.") {
            require(bytes.isNotEmpty() && bytes.size <= MAX_PROFILE_PHOTO_BYTES)
            validate(bytes)
            store.write(bytes)
            bytes
        }
    }

    fun remove() {
        if (state.value.busy) return
        runOperation("No se ha podido quitar la foto. Inténtalo de nuevo.") {
            store.delete()
            null
        }
    }

    private fun runOperation(message: String, operation: () -> ByteArray?) {
        mutableState.value = state.value.copy(busy = true, error = null)
        scope.launch {
            try {
                val bytes = withContext(dispatcher) { operation() }
                mutableState.value = ProfilePhotoState(bytes, busy = false)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableState.value = state.value.copy(busy = false, error = message)
            }
        }
    }
}
