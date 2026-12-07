package com.example.skillsup.ui.admin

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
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
import androidx.compose.material3.Switch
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
import com.example.skillsup.data.model.Noticia
import com.example.skillsup.data.model.RegistroHoras
import com.example.skillsup.data.model.RolUsuario
import com.example.skillsup.data.model.Usuario
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHorasScreen(
    onVolver: () -> Unit,
    viewModel: AdminHorasViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val usuarioActual = state.usuarioActual
    val esAdmin = usuarioActual?.rol == RolUsuario.ADMINISTRADOR
    var tabSeleccionada by remember { mutableIntStateOf(0) }

    val usuariosPorId = remember(state.usuarios) { state.usuarios.associateBy { it.id } }
    val asesoriasPorId = remember(state.asesorias) { state.asesorias.associateBy { it.id } }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(if (esAdmin) "Panel Administrador" else "Mis Horas de Servicio")
                },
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
            if (!esAdmin) {
                // Vista del Asesor Par: resumen de horas verificadas y pendientes
                val misRegistros = state.registrosHoras.filter { it.asesorId == usuarioActual?.id }
                val horasPendientes = misRegistros.filterNot { it.verificadaPorAdmin }.sumOf { it.horas }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Horas de servicio acreditadas",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${usuarioActual?.horasServicioAcumuladas ?: 0} horas verificadas",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Por verificar por coordinación: $horasPendientes hrs",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(misRegistros, key = { it.id }) { registro ->
                        val materia = asesoriasPorId[registro.asesoriaId]?.materia ?: "Asesoría registrada"
                        RegistroHorasCard(
                            registro = registro,
                            nombreAsesor = usuarioActual?.nombre ?: "Asesor",
                            materia = materia,
                            esAdmin = false,
                            onVerificar = {}
                        )
                    }
                }
            } else {
                // Vista del Administrador: 3 pestañas (Horas, Noticias, Perfiles)
                TabRow(selectedTabIndex = tabSeleccionada) {
                    Tab(
                        selected = tabSeleccionada == 0,
                        onClick = { tabSeleccionada = 0 },
                        text = { Text("Horas") }
                    )
                    Tab(
                        selected = tabSeleccionada == 1,
                        onClick = { tabSeleccionada = 1 },
                        text = { Text("Noticias") }
                    )
                    Tab(
                        selected = tabSeleccionada == 2,
                        onClick = { tabSeleccionada = 2 },
                        text = { Text("Perfiles") }
                    )
                }

                when (tabSeleccionada) {
                    0 -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.registrosHoras, key = { it.id }) { registro ->
                                val asesor = usuariosPorId[registro.asesorId]?.nombre ?: "Asesor Par"
                                val materia = asesoriasPorId[registro.asesoriaId]?.materia ?: "Asesoría"
                                RegistroHorasCard(
                                    registro = registro,
                                    nombreAsesor = asesor,
                                    materia = materia,
                                    esAdmin = true,
                                    onVerificar = {
                                        viewModel.verificarHoras(registro.id)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Se acreditaron ${registro.horas} hrs a $asesor")
                                        }
                                    }
                                )
                            }
                        }
                    }

                    1 -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.noticias, key = { it.id }) { noticia ->
                                ModeracionNoticiaCard(
                                    noticia = noticia,
                                    onAlternarAprobacion = {
                                        viewModel.moderarNoticia(noticia.id, !noticia.aprobada)
                                        scope.launch {
                                            val estado = if (!noticia.aprobada) "aprobada" else "ocultada"
                                            snackbarHostState.showSnackbar("Noticia $estado")
                                        }
                                    },
                                    onEliminar = {
                                        viewModel.eliminarNoticia(noticia.id)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Noticia eliminada")
                                        }
                                    }
                                )
                            }
                        }
                    }

                    2 -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.usuarios, key = { it.id }) { usuario ->
                                GestionUsuarioCard(
                                    usuario = usuario,
                                    esPropio = usuario.id == usuarioActual.id,
                                    onToggleActivo = {
                                        viewModel.alternarEstadoUsuario(usuario.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RegistroHorasCard(
    registro: RegistroHoras,
    nombreAsesor: String,
    materia: String,
    esAdmin: Boolean,
    onVerificar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = materia,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text("Asesor: $nombreAsesor", style = MaterialTheme.typography.bodyMedium)
            Text("Fecha: ${registro.fecha} · Duración: ${registro.horas} hrs", style = MaterialTheme.typography.bodySmall)

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (registro.verificadaPorAdmin) Icons.Filled.Verified else Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = if (registro.verificadaPorAdmin) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (registro.verificadaPorAdmin) "Verificada" else "Pendiente de validación",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                if (esAdmin && !registro.verificadaPorAdmin) {
                    Button(onClick = onVerificar) {
                        Text("Verificar")
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeracionNoticiaCard(
    noticia: Noticia,
    onAlternarAprobacion: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = noticia.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(text = noticia.contenido, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "Estado: ${if (noticia.aprobada) "Publicada" else "Pendiente de moderación"} · ${noticia.fechaPublicacion}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (noticia.aprobada) {
                    OutlinedButton(onClick = onAlternarAprobacion) {
                        Text("Ocultar")
                    }
                } else {
                    Button(onClick = onAlternarAprobacion) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Aprobar")
                    }
                }

                IconButton(onClick = onEliminar) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Eliminar noticia",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun GestionUsuarioCard(
    usuario: Usuario,
    esPropio: Boolean,
    onToggleActivo: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = usuario.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = usuario.correoInstitucional,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val infoHoras = if (usuario.rol == RolUsuario.ASESOR_PAR) {
                    " · ${usuario.horasServicioAcumuladas} hrs acreditadas"
                } else {
                    ""
                }
                Text(
                    text = "${usuario.rol.etiqueta}$infoHoras",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Switch(
                    checked = usuario.activo,
                    onCheckedChange = { onToggleActivo() },
                    enabled = !esPropio
                )
                Text(
                    text = if (usuario.activo) "Activo" else "Inactivo",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}