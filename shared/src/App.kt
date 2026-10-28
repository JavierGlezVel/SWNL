package com.app.swnl

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.reload.DevelopmentEntryPoint

@Composable
@DevelopmentEntryPoint
fun App() {
    val storage = rememberSportsStorage()
    val repository = remember(storage) { SportsRepository(storage) }
    var sports by remember { mutableStateOf<List<String>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf(false) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    fun loadSports() {
        try {
            sports = repository.load()
            loaded = true
            loadError = false
        } catch (_: Exception) {
            loadError = true
        }
    }

    LaunchedEffect(repository) { loadSports() }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.safeContentPadding().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text("Mis deportes", style = MaterialTheme.typography.headlineLarge)
                Text("Tu diario empieza con los deportes que practicas.")
                when {
                    loadError -> {
                        Text("No se han podido cargar tus deportes. Vuelve a intentarlo.")
                        Button(onClick = { loadSports() }) { Text("Reintentar") }
                    }
                    !loaded -> CircularProgressIndicator()
                    else -> {
                        Button(onClick = { editing = true; error = null }) {
                            Text("Añadir deporte")
                        }
                        if (sports.isEmpty()) {
                            Text("Todavía no tienes deportes. Añade el primero para empezar.")
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(sports, key = { it }) { sport ->
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Text(sport, modifier = Modifier.padding(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (editing && loaded && !loadError) {
                fun cancel() {
                    editing = false
                    name = ""
                    error = null
                }
                AlertDialog(
                    onDismissRequest = { cancel() },
                    title = { Text("Añadir deporte") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it; error = null },
                                label = { Text("Nombre del deporte") },
                                placeholder = { Text("Por ejemplo, Natación") },
                                singleLine = true,
                                isError = error != null,
                                supportingText = { error?.let { Text(it) } },
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            try {
                                sports = repository.add(name)
                                cancel()
                            } catch (exception: IllegalArgumentException) {
                                error = exception.message
                            } catch (_: Exception) {
                                error = "No se ha podido guardar. Vuelve a intentarlo."
                            }
                        }) { Text("Guardar") }
                    },
                    dismissButton = { TextButton(onClick = { cancel() }) { Text("Cancelar") } },
                )
            }
        }
    }
}
