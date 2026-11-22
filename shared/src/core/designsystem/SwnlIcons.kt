package com.app.swnl.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

// Local vectors keep the same shape on Android and iOS without depending on a font.
object SwnlIcons {
    val Home = outline("Inicio", "M3,10 L12,3 L21,10 M5,9 L5,21 L10,21 L10,14 L14,14 L14,21 L19,21 L19,9")
    val Training = outline("Entrenar", "M3,9 L3,15 M6,6 L6,18 M6,12 L18,12 M18,6 L18,18 M21,9 L21,15")
    val Progress = outline("Progreso", "M4,4 L4,20 L21,20 M8,15 L12,11 L15,13 L21,6 M16,6 L21,6 L21,11")
    val Nutrition = outline("Nutrición", "M4,3 L4,8 Q4,11 7,11 Q10,11 10,8 L10,3 M7,3 L7,21 M20,3 Q15,6 15,12 L20,12 M20,3 L20,21")
    val Profile = outline("Perfil", "M16,7 A4,4 0,1 1,8 7 A4,4 0,1 1,16 7 M4,21 L4,19 Q4,14 12,14 Q20,14 20,19 L20,21")

    private fun outline(name: String, path: String): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).addPath(
        pathData = addPathNodes(path),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ).build()
}
