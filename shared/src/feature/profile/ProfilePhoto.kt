package com.app.swnl.feature.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.swnl.core.design.*
import com.app.swnl.data.profile.*

@Composable
fun ProfilePhoto(userId: String, name: String, sport: String, enabled: Boolean) {
    val store = rememberProfilePhotoStore(userId)
    val scope = rememberCoroutineScope()
    val model = remember(store, scope) { ProfilePhotoModel(store, scope) }
    val state by model.state.collectAsState()
    val picker = rememberProfilePhotoPicker(model::selected)
    LaunchedEffect(model) { model.load() }
    val bitmap = remember(state.bytes) { state.bytes?.let { runCatching { decodeProfilePhoto(it) }.getOrNull() } }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(Modifier.size(80.dp).clip(CircleShape).background(SwnlGreen), contentAlignment = Alignment.Center) {
                if (bitmap != null) {
                    Image(bitmap, "Foto de perfil de $name", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Text(name.take(2).uppercase(), color = SwnlBackground, fontWeight = FontWeight.Black, fontSize = 24.sp)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(name, style = MaterialTheme.typography.headlineMedium, color = SwnlTextPrimary)
                Text(sport, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
        SwnlOutlinedButton(
            onClick = { if (model.beginSelection()) picker() },
            enabled = enabled && !state.busy,
        ) { Text(if (state.busy) "Cargando foto…" else if (bitmap == null) "Añadir foto" else "Cambiar foto") }
        if (state.bytes != null || state.error != null) {
            SwnlTextButton(onClick = model::remove, enabled = enabled && !state.busy) { Text("Quitar foto") }
        }
        Text("La foto se guarda en este dispositivo.", style = MaterialTheme.typography.bodySmall, color = SwnlTextSecondary)
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
    }
}
