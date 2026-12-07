package com.example.skillsup.ui.catalogo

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.skillsup.data.model.Asesoria
import com.example.skillsup.data.model.CatalogoMaterias
import com.example.skillsup.data.model.Modalidad
import com.example.skillsup.data.model.RolUsuario
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogoScreen(
    onIrAPublicar: () -> Unit,
    onIrACursosNoticias: () -> Unit,
    onIrAMisActividades: () -> Unit,
    onIrAAdminHoras: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: CatalogoViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val usuario = state.usuarioActual
    val puedePublicar = usuario?.rol in listOf(
        RolUsuario.ASESOR_PAR,
        RolUsuario.MAESTRO,
        RolUsuario.ADMINISTRADOR
    )
    val puedeInscribirse = usuario?.rol in listOf(
        RolUsuario.ALUMNO,
        RolUsuario.ASESOR_PAR
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Skills Up", fontWeight = FontWeight.Bold)
                        usuario?.let {
                            val extraHoras = if (it.rol == RolUsuario.ASESOR_PAR) {
                                " · ${it.horasServicioAcumuladas} hrs"
                            } else {
                                ""
                            }
                            Text(
                                text = "${it.nombre} (${it.rol.etiqueta}$extraHoras)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    if (usuario != null && usuario.rol != RolUsuario.ADMINISTRADOR) {
                        IconButton(onClick = onIrAMisActividades) {
                            Icon(
                                imageVector = Icons.Filled.School,
                                contentDescription = if (usuario.rol == RolUsuario.ALUMNO) {
                                    "Mis Inscripciones"
                                } else {
                                    "Mis Publicaciones"
                                }
                            )
                        }
                    }
                    IconButton(onClick = onIrACursosNoticias) {
                        Icon(Icons.Filled.Book, contentDescription = "Cursos y Noticias")
                    }
                    if (usuario?.rol == RolUsuario.ADMINISTRADOR || usuario?.rol == RolUsuario.ASESOR_PAR) {
                        IconButton(onClick = onIrAAdminHoras) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = "Horas y Admin")
                        }
                    }
                    IconButton(onClick = onCerrarSesion) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión")
                    }
                }
            )
        },
        floatingActionButton = {
            if (puedePublicar) {
                FloatingActionButton(onClick = onIrAPublicar) {
                    Icon(Icons.Filled.Add, contentDescription = "Publicar asesoría")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = state.textoBusqueda,
                onValueChange = viewModel::onBusquedaChange,
                placeholder = { Text("Buscar materia, asesor o material...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.textoBusqueda.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onBusquedaChange("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Limpiar")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // REQ-07: FilterChip de selección múltiple por modalidad
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Modalidad.entries.forEach { modalidad ->
                    val seleccionado = modalidad in state.modalidadesSeleccionadas
                    FilterChip(
                        selected = seleccionado,
                        onClick = { viewModel.toggleModalidad(modalidad) },
                        label = { Text(modalidad.etiqueta) },
                        leadingIcon = if (seleccionado) {
                            { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        } else null
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                if (state.materiasSeleccionadas.isNotEmpty() || state.modalidadesSeleccionadas.isNotEmpty()) {
                    TextButton(onClick = viewModel::limpiarFiltros) {
                        Text("Limpiar")
                    }
                }
            }

            // REQ-07: FilterChip de selección múltiple por materias oficiales
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                items(CatalogoMaterias.oficiales) { materia ->
                    val seleccionada = materia in state.materiasSeleccionadas
                    FilterChip(
                        selected = seleccionada,
                        onClick = { viewModel.toggleMateria(materia) },
                        label = { Text(materia) },
                        leadingIcon = if (seleccionada) {
                            { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        } else null
                    )
                }
            }

            if (state.asesoriasFiltradas.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No hay asesorías con esos filtros",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = viewModel::limpiarFiltros) {
                        Text("Mostrar todas")
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.asesoriasFiltradas, key = { it.id }) { asesoria ->
                        AsesoriaCard(
                            asesoria = asesoria,
                            usuarioActualId = usuario?.id ?: "",
                            esAsesorPropio = usuario?.id == asesoria.asesorId,
                            puedeInscribirse = puedeInscribirse,
                            onSolicitarClick = {
                                val mensaje = viewModel.solicitarOCancelarAsesoria(asesoria.id)
                                scope.launch {
                                    snackbarHostState.showSnackbar(mensaje)
                                }
                            }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            }
        }
    }
}

@Composable
private fun AsesoriaCard(
    asesoria: Asesoria,
    usuarioActualId: String,
    esAsesorPropio: Boolean,
    puedeInscribirse: Boolean,
    onSolicitarClick: () -> Unit
) {
    val inscrito = usuarioActualId in asesoria.inscritosIds
    val cupoLleno = asesoria.inscritosIds.size >= asesoria.cupoMaximo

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
                    text = asesoria.materia,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                AssistChip(
                    onClick = {},
                    label = {
                        Text(
                            text = asesoria.modalidad.etiqueta,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (asesoria.modalidad == Modalidad.VIRTUAL) {
                                Icons.Filled.Videocam
                            } else {
                                Icons.Filled.LocationOn
                            },
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Asesor: ${asesoria.asesorNombre}", style = MaterialTheme.typography.bodyMedium)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(asesoria.fecha, style = MaterialTheme.typography.bodyMedium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(asesoria.horaInicio, style = MaterialTheme.typography.bodyMedium)
                }
            }

            if (asesoria.enlaceOUbicacion.isNotBlank()) {
                Text(
                    text = if (asesoria.modalidad == Modalidad.VIRTUAL) {
                        "Enlace: ${asesoria.enlaceOUbicacion}"
                    } else {
                        "Lugar: ${asesoria.enlaceOUbicacion}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (asesoria.materialApoyoUrl.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Material: ${asesoria.materialApoyoUrl}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cupo: ${asesoria.inscritosIds.size} / ${asesoria.cupoMaximo} alumnos",
                    style = MaterialTheme.typography.labelLarge
                )

                when {
                    esAsesorPropio -> {
                        Text(
                            text = "Tu asesoría",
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
                        OutlinedButton(onClick = onSolicitarClick) {
                            Text("Cancelar lugar")
                        }
                    }
                    else -> {
                        Button(
                            onClick = onSolicitarClick,
                            enabled = !cupoLleno
                        ) {
                            Text(if (cupoLleno) "Cupo lleno" else "Solicitar")
                        }
                    }
                }
            }
        }
    }
}