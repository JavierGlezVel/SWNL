@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.app.swnl.data.preferences

import androidx.compose.runtime.Composable
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

private val unitsRepository: UnitsRepository by lazy {
    val directory = requireNotNull(NSFileManager.defaultManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )).path
    createUnitsRepository("${requireNotNull(directory)}/$preferencesFileName")
}

@Composable
actual fun rememberUnitsRepository(): UnitsRepository = unitsRepository
