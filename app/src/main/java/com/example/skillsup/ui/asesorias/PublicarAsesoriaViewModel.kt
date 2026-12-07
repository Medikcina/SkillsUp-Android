package com.example.skillsup.ui.asesorias

import androidx.lifecycle.ViewModel
import com.example.skillsup.data.model.Asesoria
import com.example.skillsup.data.model.CatalogoMaterias
import com.example.skillsup.data.model.Modalidad
import com.example.skillsup.data.repository.SkillsUpRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PublicarAsesoriaUiState(
    val materia: String = CatalogoMaterias.oficiales.first(),
    val fecha: String = "",
    val horaInicio: String = "10:00",
    val cupoMaximo: Int = 5,
    val modalidad: Modalidad = Modalidad.VIRTUAL,
    val enlaceOUbicacion: String = "",
    val materialApoyo: String = "",
    val error: String? = null
)

class PublicarAsesoriaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PublicarAsesoriaUiState())
    val uiState: StateFlow<PublicarAsesoriaUiState> = _uiState.asStateFlow()

    fun onMateriaChange(valor: String) {
        _uiState.update { it.copy(materia = valor, error = null) }
    }

    fun onFechaChange(valor: String) {
        _uiState.update { it.copy(fecha = valor, error = null) }
    }

    fun onHoraChange(valor: String) {
        _uiState.update { it.copy(horaInicio = valor, error = null) }
    }

    fun onCupoChange(valor: Int) {
        _uiState.update { it.copy(cupoMaximo = valor.coerceIn(1, 15)) }
    }

    fun onModalidadChange(valor: Modalidad) {
        _uiState.update { it.copy(modalidad = valor) }
    }

    fun onEnlaceOUbicacionChange(valor: String) {
        _uiState.update { it.copy(enlaceOUbicacion = valor, error = null) }
    }

    fun onMaterialApoyoChange(valor: String) {
        _uiState.update { it.copy(materialApoyo = valor) }
    }

    fun publicar(onPublicado: () -> Unit) {
        val state = _uiState.value
        val usuario = SkillsUpRepository.usuarioActual.value

        if (usuario == null) {
            _uiState.update { it.copy(error = "No hay sesión activa") }
            return
        }
        if (state.fecha.isBlank()) {
            _uiState.update { it.copy(error = "Selecciona una fecha en el calendario") }
            return
        }
        if (state.enlaceOUbicacion.isBlank()) {
            val campo = if (state.modalidad == Modalidad.VIRTUAL) "enlace de videollamada" else "aula o laboratorio"
            _uiState.update { it.copy(error = "Ingresa el $campo") }
            return
        }

        SkillsUpRepository.publicarAsesoria(
            Asesoria(
                asesorId = usuario.id,
                asesorNombre = usuario.nombre,
                materia = state.materia,
                fecha = state.fecha,
                horaInicio = state.horaInicio,
                cupoMaximo = state.cupoMaximo,
                modalidad = state.modalidad,
                enlaceOUbicacion = state.enlaceOUbicacion.trim(),
                materialApoyoUrl = state.materialApoyo.trim()
            )
        )
        onPublicado()
    }
}