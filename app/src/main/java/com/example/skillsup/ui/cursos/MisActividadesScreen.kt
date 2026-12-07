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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.skillsup.data.model.Asesoria
import com.example.skillsup.data.model.Curso
import com.example.skillsup.data.model.Modalidad
import com.example.skillsup.data.model.RolUsuario
import com.example.skillsup.data.model.Usuario
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisActividadesScreen(
    onVolver: () -> Unit,
    viewModel: MisActividadesViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Para Asesor Par abrimos directo en Asesorías; para Alumno y Maestro en Cursos
    val tabInicial = if (state.usuarioActual?.rol == RolUsuario.ASESOR_PAR) 1 else 0
    var tabSeleccionada by remember(tabInicial) { mutableIntStateOf(tabInicial) }

    val tituloPantalla = if (state.esAlumno) "Mis Inscripciones" else "Mis Publicaciones"

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(tituloPantalla) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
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
                    text = { Text("Cursos (${state.misCursos.size})") }
                )
                Tab(
                    selected = tabSeleccionada == 1,
                    onClick = { tabSeleccionada = 1 },
                    text = { Text("Asesorías (${state.misAsesorias.size})") }
                )
            }

            if (tabSeleccionada == 0) {
                if (state.misCursos.isEmpty()) {
                    EstadoVacio(
                        mensaje = if (state.esAlumno) {
                            "Aún no estás inscrito en ningún curso."
                        } else {
                            "Aún no has publicado cursos."
                        }
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.misCursos, key = { it.id }) { curso ->
                            MiCursoCard(
                                curso = curso,
                                esAlumno = state.esAlumno,
                                usuariosPorId = state.usuariosPorId,
                                onCancelar = {
                                    val msg = viewModel.cancelarInscripcionCurso(curso.id)
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )
                        }
                    }
                }
            } else {
                if (state.misAsesorias.isEmpty()) {
                    EstadoVacio(
                        mensaje = if (state.esAlumno) {
                            "Aún no has solicitado ninguna asesoría."
                        } else {
                            "Aún no has publicado asesorías."
                        }
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.misAsesorias, key = { it.id }) { asesoria ->
                            MiAsesoriaCard(
                                asesoria = asesoria,
                                esAlumno = state.esAlumno,
                                usuariosPorId = state.usuariosPorId,
                                onCancelar = {
                                    val msg = viewModel.cancelarSolicitudAsesoria(asesoria.id)
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiCursoCard(
    curso: Curso,
    esAlumno: Boolean,
    usuariosPorId: Map<String, Usuario>,
    onCancelar: () -> Unit
) {
    val nombresInscritos = curso.inscritosIds.mapNotNull { usuariosPorId[it]?.nombre }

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
                Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Inicio: ${curso.fechaInicio}", style = MaterialTheme.typography.bodySmall)
            }

            if (esAlumno) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(curso.maestroNombre, style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(onClick = onCancelar) {
                        Text("Cancelar")
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Group, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Inscritos (${curso.inscritosIds.size}): ${
                            if (nombresInscritos.isEmpty()) "Sin alumnos aún"
                            else nombresInscritos.joinToString(", ")
                        }",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun MiAsesoriaCard(
    asesoria: Asesoria,
    esAlumno: Boolean,
    usuariosPorId: Map<String, Usuario>,
    onCancelar: () -> Unit
) {
    val nombresInscritos = asesoria.inscritosIds.mapNotNull { usuariosPorId[it]?.nombre }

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

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(asesoria.fecha, style = MaterialTheme.typography.bodySmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(asesoria.horaInicio, style = MaterialTheme.typography.bodySmall)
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

            if (esAlumno) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Asesor: ${asesoria.asesorNombre}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedButton(onClick = onCancelar) {
                        Text("Cancelar lugar")
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Group, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Cupo ${asesoria.inscritosIds.size}/${asesoria.cupoMaximo}: ${
                            if (nombresInscritos.isEmpty()) "Sin alumnos aún"
                            else nombresInscritos.joinToString(", ")
                        }",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun EstadoVacio(mensaje: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = mensaje,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}