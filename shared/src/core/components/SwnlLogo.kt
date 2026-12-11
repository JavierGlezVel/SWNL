package com.app.swnl.core.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.app.swnl.resources.Res
import com.app.swnl.resources.swnl_logo
import org.jetbrains.compose.resources.painterResource

@Composable
fun SwnlLogo(modifier: Modifier = Modifier) {
    Image(painterResource(Res.drawable.swnl_logo), "Logo de SWNL", modifier.clip(RoundedCornerShape(16.dp)))
}
