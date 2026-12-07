package com.example.skillsup.ui.catalogo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillsup.data.model.Asesoria
import com.example.skillsup.data.model.Modalidad
import com.example.skillsup.data.model.Usuario
import com.example.skillsup.data.repository.SkillsUpRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class CatalogoUiState(
    val usuarioActual: Usuario? = null,
    val asesoriasFiltradas: List<Asesoria> = emptyList(),
    val materiasSeleccionadas: Set<String> = emptySet(),
    val modalidadesSeleccionadas: Set<Modalidad> = emptySet(),
    val textoBusqueda: String = ""
)

class CatalogoViewModel : ViewModel() {

    private val _materias = MutableStateFlow<Set<String>>(emptySet())
    private val _modalidades = MutableStateFlow<Set<Modalidad>>(emptySet())
    private val _busqueda = MutableStateFlow("")

    val uiState: StateFlow<CatalogoUiState> = combine(
        SkillsUpRepository.usuarioActual,
        SkillsUpRepository.asesorias,
        _materias,
        _modalidades,
        _busqueda
    ) { usuario, asesorias, materiasSel, modalidadesSel, busqueda ->
        val filtradas = asesorias.filter { item ->
            val coincideMateria = materiasSel.isEmpty() || item.materia in materiasSel
            val coincideModalidad = modalidadesSel.isEmpty() || item.modalidad in modalidadesSel
            val coincideTexto = busqueda.isBlank() ||
                    item.materia.contains(busqueda, ignoreCase = true) ||
                    item.asesorNombre.contains(busqueda, ignoreCase = true) ||
                    item.materialApoyoUrl.contains(busqueda, ignoreCase = true)

            coincideMateria && coincideModalidad && coincideTexto
        }

        CatalogoUiState(
            usuarioActual = usuario,
            asesoriasFiltradas = filtradas,
            materiasSeleccionadas = materiasSel,
            modalidadesSeleccionadas = modalidadesSel,
            textoBusqueda = busqueda
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CatalogoUiState()
    )

    fun onBusquedaChange(texto: String) {
        _busqueda.value = texto
    }

    fun toggleMateria(materia: String) {
        _materias.update { actual ->
            if (materia in actual) actual - materia else actual + materia
        }
    }

    fun toggleModalidad(modalidad: Modalidad) {
        _modalidades.update { actual ->
            if (modalidad in actual) actual - modalidad else actual + modalidad
        }
    }

    fun limpiarFiltros() {
        _materias.value = emptySet()
        _modalidades.value = emptySet()
        _busqueda.value = ""
    }

    fun solicitarOCancelarAsesoria(asesoriaId: String): String {
        val usuario = SkillsUpRepository.usuarioActual.value ?: return "Inicia sesión primero"
        return SkillsUpRepository.alternarSolicitudAsesoria(asesoriaId, usuario.id)
    }
}