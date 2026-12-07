package com.example.skillsup.ui.asesorias

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.skillsup.data.model.CatalogoMaterias
import com.example.skillsup.data.model.Modalidad
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicarAsesoriaScreen(
    onVolver: () -> Unit,
    onPublicado: () -> Unit,
    viewModel: PublicarAsesoriaViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    var menuMateriasAbierto by remember { mutableStateOf(false) }
    var mostrarDatePicker by remember { mutableStateOf(false) }
    var mostrarTimePicker by remember { mutableStateOf(false) }

    // Inicio del día actual en UTC para bloquear fechas pasadas en DatePicker
    val hoyUtcMillis = remember {
        val local = Calendar.getInstance()
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
    }

    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis >= hoyUtcMillis
            }
        }
    )

    val timePickerState = rememberTimePickerState(
        initialHour = 10,
        initialMinute = 0,
        is24Hour = true
    )

    if (mostrarDatePicker) {
        DatePickerDialog(
            onDismissRequest = { mostrarDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            viewModel.onFechaChange(sdf.format(Date(millis)))
                        }
                        mostrarDatePicker = false
                    }
                ) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDatePicker = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (mostrarTimePicker) {
        AlertDialog(
            onDismissRequest = { mostrarTimePicker = false },
            title = { Text("Hora de inicio") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val horaFormateada = String.format(
                            Locale.getDefault(),
                            "%02d:%02d",
                            timePickerState.hour,
                            timePickerState.minute
                        )
                        viewModel.onHoraChange(horaFormateada)
                        mostrarTimePicker = false
                    }
                ) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarTimePicker = false }) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Publicar Asesoría") },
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
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // REQ-05: ExposedDropdownMenu de materias oficiales
            ExposedDropdownMenuBox(
                expanded = menuMateriasAbierto,
                onExpandedChange = { menuMateriasAbierto = !menuMateriasAbierto }
            ) {
                @Suppress("DEPRECATION")
                OutlinedTextField(
                    value = state.materia,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Materia a impartir") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuMateriasAbierto)
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = menuMateriasAbierto,
                    onDismissRequest = { menuMateriasAbierto = false }
                ) {
                    CatalogoMaterias.oficiales.forEach { materia ->
                        DropdownMenuItem(
                            text = { Text(materia) },
                            onClick = {
                                viewModel.onMateriaChange(materia)
                                menuMateriasAbierto = false
                            }
                        )
                    }
                }
            }

            // REQ-05: DatePicker (bloquea fechas pasadas) y TimePicker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = state.fecha,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fecha") },
                        placeholder = { Text("DD/MM/AAAA") },
                        leadingIcon = { Icon(Icons.Filled.CalendarToday, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { mostrarDatePicker = true }
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = state.horaInicio,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Hora") },
                        leadingIcon = { Icon(Icons.Filled.Schedule, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { mostrarTimePicker = true }
                    )
                }
            }

            // REQ-05: Slider con pasos discretos (1 a 15 alumnos)
            Column {
                Text(
                    text = "Cupo máximo de alumnos: ${state.cupoMaximo}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Slider(
                    value = state.cupoMaximo.toFloat(),
                    onValueChange = { viewModel.onCupoChange(it.roundToInt()) },
                    valueRange = 1f..15f,
                    steps = 13
                )
            }

            // REQ-05: Modalidad con chips de selección única (ChoiceChip)
            Column {
                Text(
                    text = "Modalidad",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Modalidad.entries.forEach { modalidad ->
                        val seleccionada = state.modalidad == modalidad
                        FilterChip(
                            selected = seleccionada,
                            onClick = { viewModel.onModalidadChange(modalidad) },
                            label = { Text(modalidad.etiqueta) },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (seleccionada) {
                                        Icons.Filled.Check
                                    } else if (modalidad == Modalidad.VIRTUAL) {
                                        Icons.Filled.Videocam
                                    } else {
                                        Icons.Filled.LocationOn
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = state.enlaceOUbicacion,
                onValueChange = viewModel::onEnlaceOUbicacionChange,
                label = {
                    Text(
                        if (state.modalidad == Modalidad.VIRTUAL) {
                            "Enlace de videollamada (Meet / Zoom)"
                        } else {
                            "Aula o laboratorio (FIM)"
                        }
                    )
                },
                placeholder = {
                    Text(
                        if (state.modalidad == Modalidad.VIRTUAL) {
                            "https://meet.google.com/..."
                        } else {
                            "Ej. Aula 104 o Lab. Cómputo 2"
                        }
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.materialApoyo,
                onValueChange = viewModel::onMaterialApoyoChange,
                label = { Text("Material de apoyo (opcional)") },
                placeholder = { Text("Ej. Guía de ejercicios PDF o enlace a Drive") },
                leadingIcon = { Icon(Icons.Filled.Description, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            state.error?.let { mensaje ->
                Text(
                    text = mensaje,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = { viewModel.publicar(onPublicado) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Publicar asesoría")
            }
        }
    }
}