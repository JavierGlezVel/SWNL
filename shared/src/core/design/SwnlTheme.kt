package com.app.swnl.core.design

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SwnlColorScheme =
    darkColorScheme(

        primary =
            SwnlGreen,

        onPrimary =
            SwnlBackground,

        primaryContainer =
            SwnlGreenDark,

        onPrimaryContainer =
            SwnlTextPrimary,

        background =
            SwnlBackground,

        onBackground =
            SwnlTextPrimary,

        surface =
            SwnlSurface,

        onSurface =
            SwnlTextPrimary,

        surfaceVariant =
            SwnlSurfaceElevated,

        onSurfaceVariant =
            SwnlTextSecondary,

        outline =
            SwnlBorder,

        error =
            SwnlError
    )

private val SwnlTypography =
    Typography(

        displayLarge =
            TextStyle(
                fontFamily =
                    FontFamily.SansSerif,
                fontWeight =
                    FontWeight.Black,
                fontSize =
                    52.sp,
                lineHeight =
                    56.sp
            ),

        headlineLarge =
            TextStyle(
                fontFamily =
                    FontFamily.SansSerif,
                fontWeight =
                    FontWeight.ExtraBold,
                fontSize =
                    32.sp,
                lineHeight =
                    38.sp
            ),

        headlineMedium =
            TextStyle(
                fontFamily =
                    FontFamily.SansSerif,
                fontWeight =
                    FontWeight.Bold,
                fontSize =
                    24.sp,
                lineHeight =
                    30.sp
            ),

        titleLarge =
            TextStyle(
                fontFamily =
                    FontFamily.SansSerif,
                fontWeight =
                    FontWeight.Bold,
                fontSize =
                    20.sp
            ),

        bodyLarge =
            TextStyle(
                fontFamily =
                    FontFamily.SansSerif,
                fontWeight =
                    FontWeight.Normal,
                fontSize =
                    16.sp,
                lineHeight =
                    24.sp
            ),

        bodyMedium =
            TextStyle(
                fontFamily =
                    FontFamily.SansSerif,
                fontWeight =
                    FontWeight.Normal,
                fontSize =
                    14.sp,
                lineHeight =
                    20.sp
            ),

        labelLarge =
            TextStyle(
                fontFamily =
                    FontFamily.SansSerif,
                fontWeight =
                    FontWeight.Bold,
                fontSize =
                    14.sp
            )
    )

private val SwnlShapes =
    Shapes(

        small =
            RoundedCornerShape(
                12.dp
            ),

        medium =
            RoundedCornerShape(
                18.dp
            ),

        large =
            RoundedCornerShape(
                26.dp
            )
    )

@Composable
fun SwnlTheme(
    content: @Composable () -> Unit
) {

    MaterialTheme(
        colorScheme =
            SwnlColorScheme,

        typography =
            SwnlTypography,

        shapes =
            SwnlShapes,

        content =
            content
    )
}
/** Scope the accent to a destination, including its dialogs and controls. */
@Composable
fun SwnlSectionTheme(accent: androidx.compose.ui.graphics.Color, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = accent, onPrimary = SwnlBackground,
            primaryContainer = accent.copy(alpha = 0.2f), onPrimaryContainer = accent,
            secondary = accent, onSecondary = SwnlBackground,
            secondaryContainer = accent.copy(alpha = 0.2f), onSecondaryContainer = accent,
            tertiary = accent, onTertiary = SwnlBackground,
        ), content = content,
    )
}
