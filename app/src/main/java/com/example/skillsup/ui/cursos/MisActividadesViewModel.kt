package com.example.skillsup.ui.cursos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillsup.data.model.Asesoria
import com.example.skillsup.data.model.Curso
import com.example.skillsup.data.model.RolUsuario
import com.example.skillsup.data.model.Usuario
import com.example.skillsup.data.repository.SkillsUpRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class MisActividadesUiState(
    val usuarioActual: Usuario? = null,
    val misCursos: List<Curso> = emptyList(),
    val misAsesorias: List<Asesoria> = emptyList(),
    val usuariosPorId: Map<String, Usuario> = emptyMap(),
    val esAlumno: Boolean = true
)

class MisActividadesViewModel : ViewModel() {

    val uiState: StateFlow<MisActividadesUiState> = combine(
        SkillsUpRepository.usuarioActual,
        SkillsUpRepository.cursos,
        SkillsUpRepository.asesorias,
        SkillsUpRepository.usuarios
    ) { usuario, cursos, asesorias, usuarios ->
        val esAlumno = usuario?.rol == RolUsuario.ALUMNO
        val uid = usuario?.id ?: ""

        val cursosFiltrados = if (esAlumno) {
            cursos.filter { uid in it.inscritosIds }
        } else {
            cursos.filter { it.maestroId == uid }
        }

        val asesoriasFiltradas = if (esAlumno) {
            asesorias.filter { uid in it.inscritosIds }
        } else {
            asesorias.filter { it.asesorId == uid }
        }

        MisActividadesUiState(
            usuarioActual = usuario,
            misCursos = cursosFiltrados,
            misAsesorias = asesoriasFiltradas,
            usuariosPorId = usuarios.associateBy { it.id },
            esAlumno = esAlumno
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MisActividadesUiState()
    )

    fun cancelarInscripcionCurso(cursoId: String): String {
        val uid = SkillsUpRepository.usuarioActual.value?.id ?: return "Inicia sesión primero"
        SkillsUpRepository.alternarInscripcionCurso(cursoId, uid)
        return "Cancelaste tu inscripción al curso"
    }

    fun cancelarSolicitudAsesoria(asesoriaId: String): String {
        val uid = SkillsUpRepository.usuarioActual.value?.id ?: return "Inicia sesión primero"
        return SkillsUpRepository.alternarSolicitudAsesoria(asesoriaId, uid)
    }
}