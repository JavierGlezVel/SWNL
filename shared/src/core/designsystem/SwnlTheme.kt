package com.app.swnl.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Shared by Android and iOS. Screens consume semantic roles through MaterialTheme.
private val SwnlColors = darkColorScheme(
    primary = Color(0xFFB4F34A),
    onPrimary = Color(0xFF172100),
    primaryContainer = Color(0xFF304516),
    onPrimaryContainer = Color(0xFFD5FFA1),
    secondary = Color(0xFFB8C7A4),
    onSecondary = Color(0xFF24321B),
    secondaryContainer = Color(0xFF35452A),
    onSecondaryContainer = Color(0xFFD4E9BD),
    tertiary = Color(0xFFA8D5DF),
    onTertiary = Color(0xFF00363F),
    tertiaryContainer = Color(0xFF204D56),
    onTertiaryContainer = Color(0xFFC5F1FB),
    background = Color(0xFF101310),
    onBackground = Color(0xFFF0F3EA),
    surface = Color(0xFF101310),
    onSurface = Color(0xFFF0F3EA),
    surfaceVariant = Color(0xFF30372D),
    onSurfaceVariant = Color(0xFFBEC8B6),
    surfaceTint = Color(0xFFB4F34A),
    surfaceDim = Color(0xFF101310),
    surfaceBright = Color(0xFF363B33),
    surfaceContainerLowest = Color(0xFF0B0E0B),
    surfaceContainerLow = Color(0xFF181C17),
    surfaceContainer = Color(0xFF1D221B),
    surfaceContainerHigh = Color(0xFF282E25),
    surfaceContainerHighest = Color(0xFF333A30),
    outline = Color(0xFF899480),
    outlineVariant = Color(0xFF414B39),
    inverseSurface = Color(0xFFE1E6D9),
    inverseOnSurface = Color(0xFF292F25),
    inversePrimary = Color(0xFF486600),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

private val SwnlTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 56.sp,
        lineHeight = 64.sp,
        letterSpacing = (-2).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 17.sp,
        lineHeight = 26.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 1.sp,
    ),
)

private val SwnlShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun SwnlTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SwnlColors,
        typography = SwnlTypography,
        shapes = SwnlShapes,
        content = content,
    )
}
