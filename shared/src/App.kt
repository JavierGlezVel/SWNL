package com.app.swnl

import androidx.compose.foundation.layout.fillMaxSize
import com.app.swnl.core.designsystem.SwnlTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.app.swnl.app.AppNavigation
import org.jetbrains.compose.reload.DevelopmentEntryPoint

@Composable
@Preview
@DevelopmentEntryPoint
fun App() {

    SwnlTheme {

        Surface(
            modifier = Modifier.fillMaxSize()
        ) {

            AppNavigation()
        }
    }
}