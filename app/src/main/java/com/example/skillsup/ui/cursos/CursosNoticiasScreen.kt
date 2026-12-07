package com.example.skillsup.ui.cursos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.skillsup.data.model.Curso
import com.example.skillsup.data.model.Noticia
import com.example.skillsup.data.model.RolUsuario
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CursosNoticiasScreen(
    onVolver: () -> Unit,
    viewModel: CursosNoticiasViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var tabSeleccionada by remember { mutableIntStateOf(0) }
    var mostrarDialogoCurso by remember { mutableStateOf(false) }
    var mostrarDialogoNoticia by remember { mutableStateOf(false) }

    val usuario = state.usuarioActual
    val puedePublicar = usuario?.rol in listOf(RolUsuario.MAESTRO, RolUsuario.ADMINISTRADOR)
    val puedeInscribirse = usuario?.rol in listOf(RolUsuario.ALUMNO, RolUsuario.ASESOR_PAR)

    if (mostrarDialogoCurso) {
        DialogoNuevoCurso(
            onDismiss = { mostrarDialogoCurso = false },
            onConfirmar = { titulo, descripcion, fecha ->
                if (viewModel.publicarCurso(titulo, descripcion, fecha)) {
                    mostrarDialogoCurso = false
                    scope.launch { snackbarHostState.showSnackbar("Curso publicado correctamente") }
                }
            }
        )
    }

    if (mostrarDialogoNoticia) {
        DialogoNuevaNoticia(
            onDismiss = { mostrarDialogoNoticia = false },
            onConfirmar = { titulo, contenido ->
                if (viewModel.publicarNoticia(titulo, contenido)) {
                    mostrarDialogoNoticia = false
                    val aviso = if (usuario?.rol == RolUsuario.ADMINISTRADOR) {
                        "Noticia publicada"
                    } else {
                        "Noticia enviada a moderación del administrador"
                    }
                    scope.launch { snackbarHostState.showSnackbar(aviso) }
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Cursos y Noticias") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            if (puedePublicar) {
                FloatingActionButton(
                    onClick = {
                        if (tabSeleccionada == 0) mostrarDialogoCurso = true else mostrarDialogoNoticia = true
                    }
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Publicar")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = tabSeleccionada) {
                Tab(
                    selected = tabSeleccionada == 0,
                    onClick = { tabSeleccionada = 0 },
                    text = { Text("Cursos (${state.cursos.size})") }
                )
                Tab(
                    selected = tabSeleccionada == 1,
                    onClick = { tabSeleccionada = 1 },
                    text = { Text("Noticias (${state.noticiasVisibles.size})") }
                )
            }

            if (tabSeleccionada == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.cursos, key = { it.id }) { curso ->
                        CursoCard(
                            curso = curso,
                            usuarioActualId = usuario?.id ?: "",
                            esMaestroPropio = usuario?.id == curso.maestroId,
                            puedeInscribirse = puedeInscribirse,
                            onInscribirse = {
                                val msg = viewModel.alternarInscripcion(curso.id)
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.noticiasVisibles, key = { it.id }) { noticia ->
                        NoticiaCard(noticia = noticia)
                    }
                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            }
        }
    }
}

@Composable
private fun CursoCard(
    curso: Curso,
    usuarioActualId: String,
    esMaestroPropio: Boolean,
    puedeInscribirse: Boolean,
    onInscribirse: () -> Unit
) {
    val inscrito = usuarioActualId in curso.inscritosIds

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = curso.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = curso.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Docente: ${curso.maestroNombre}", style = MaterialTheme.typography.bodySmall)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Inicio: ${curso.fechaInicio}", style = MaterialTheme.typography.bodySmall)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Inscritos: ${curso.inscritosIds.size}",
                    style = MaterialTheme.typography.labelLarge
                )
                when {
                    esMaestroPropio -> {
                        Text(
                            text = "Tu curso",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    !puedeInscribirse -> {
                        Text(
                            text = "Solo estudiantes",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    inscrito -> {
                        OutlinedButton(onClick = onInscribirse) {
                            Text("Cancelar")
                        }
                    }
                    else -> {
                        Button(onClick = onInscribirse) {
                            Text("Inscribirme")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoticiaCard(noticia: Noticia) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = noticia.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (!noticia.aprobada) {
                    AssistChip(
                        onClick = {},
                        label = { Text("Pendiente", maxLines = 1, softWrap = false) }
                    )
                }
            }
            Text(text = noticia.contenido, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "Publicado el ${noticia.fechaPublicacion}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DialogoNuevoCurso(
    onDismiss: () -> Unit,
    onConfirmar: (String, String, String) -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var fechaInicio by remember { mutableStateOf("18/12/2026") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Publicar nuevo curso") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título del curso") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fechaInicio,
                    onValueChange = { fechaInicio = it },
                    label = { Text("Fecha de inicio (DD/MM/AAAA)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmar(titulo, descripcion, fechaInicio) },
                enabled = titulo.isNotBlank() && descripcion.isNotBlank() && fechaInicio.isNotBlank()
            ) { Text("Publicar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun DialogoNuevaNoticia(
    onDismiss: () -> Unit,
    onConfirmar: (String, String) -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var contenido by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Publicar noticia") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = contenido,
                    onValueChange = { contenido = it },
                    label = { Text("Contenido") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmar(titulo, contenido) },
                enabled = titulo.isNotBlank() && contenido.isNotBlank()
            ) { Text("Publicar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}