@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.app.swnl.data.profile

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.interop.LocalUIViewController
import kotlinx.cinterop.*
import org.jetbrains.skia.Image
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.*
import platform.PhotosUI.*
import platform.UIKit.*
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.posix.memcpy
import kotlin.math.max

@Composable
actual fun rememberProfilePhotoStore(userId: String): ProfilePhotoStore = remember(userId) {
    val directory = requireNotNull(NSFileManager.defaultManager.URLForDirectory(
        NSApplicationSupportDirectory, NSUserDomainMask, null, true, null,
    ))
    val url = requireNotNull(directory.URLByAppendingPathComponent(profilePhotoFileName(userId)))
    object : ProfilePhotoStore {
        override fun read(): ByteArray? {
            if (!NSFileManager.defaultManager.fileExistsAtPath(requireNotNull(url.path))) return null
            return requireNotNull(NSData.dataWithContentsOfURL(url)).toBytes()
        }
        override fun write(bytes: ByteArray) { check(bytes.toData().writeToURL(url, atomically = true)) }
        override fun delete() {
            if (NSFileManager.defaultManager.fileExistsAtPath(requireNotNull(url.path))) {
                check(NSFileManager.defaultManager.removeItemAtURL(url, null))
            }
        }
    }
}

@Composable
actual fun rememberProfilePhotoPicker(onResult: (Result<ByteArray?>) -> Unit): () -> Unit {
    val controller = LocalUIViewController.current
    val callback by rememberUpdatedState(onResult)
    // PHPicker's delegate is weak; remember it until the screen leaves composition.
    val delegate = remember {
        object : NSObject(), PHPickerViewControllerDelegateProtocol {
            override fun picker(picker: PHPickerViewController, didFinishPicking: List<*>) {
                picker.dismissViewControllerAnimated(true, null)
                val result = didFinishPicking.firstOrNull() as? PHPickerResult
                if (result == null) { callback(Result.success(null)); return }
                result.itemProvider.loadDataRepresentationForTypeIdentifier("public.image") { data, error ->
                    val photo = runCatching {
                        require(error == null && data != null && data.length <= MAX_PROFILE_PHOTO_BYTES.toULong())
                        val original = requireNotNull(UIImage.imageWithData(data))
                        val width = original.size.useContents { width }
                        val height = original.size.useContents { height }
                        require(width > 0 && height > 0)
                        val scale = minOf(1.0, 512.0 / max(width, height))
                        UIGraphicsBeginImageContextWithOptions(CGSizeMake(width * scale, height * scale), true, 1.0)
                        try {
                            original.drawInRect(CGRectMake(0.0, 0.0, width * scale, height * scale))
                            val resized = requireNotNull(UIGraphicsGetImageFromCurrentImageContext())
                            requireNotNull(UIImageJPEGRepresentation(resized, 0.85)).toBytes()
                        } finally { UIGraphicsEndImageContext() }
                    }
                    dispatch_async(dispatch_get_main_queue()) { callback(photo) }
                }
            }
        }
    }
    return {
        try {
            val configuration = PHPickerConfiguration().apply {
                selectionLimit = 1
                filter = PHPickerFilter.imagesFilter
            }
            val picker = PHPickerViewController(configuration)
            picker.delegate = delegate
            controller.presentViewController(picker, true, null)
        } catch (error: Exception) { callback(Result.failure(error)) }
    }
}

actual fun decodeProfilePhoto(bytes: ByteArray): ImageBitmap = Image.makeFromEncoded(bytes).toComposeImageBitmap()

private fun NSData.toBytes(): ByteArray {
    require(length <= MAX_PROFILE_PHOTO_BYTES.toULong())
    return ByteArray(length.toInt()).also { result ->
        if (result.isNotEmpty()) result.usePinned { memcpy(it.addressOf(0), bytes, length) }
    }
}

private fun ByteArray.toData(): NSData = usePinned { NSData.create(bytes = it.addressOf(0), length = size.toULong()) }
