package com.example.skillsup.ui.cursos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillsup.data.model.Curso
import com.example.skillsup.data.model.Noticia
import com.example.skillsup.data.model.RolUsuario
import com.example.skillsup.data.model.Usuario
import com.example.skillsup.data.repository.SkillsUpRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CursosNoticiasUiState(
    val usuarioActual: Usuario? = null,
    val cursos: List<Curso> = emptyList(),
    val noticiasVisibles: List<Noticia> = emptyList()
)

class CursosNoticiasViewModel : ViewModel() {

    val uiState: StateFlow<CursosNoticiasUiState> = combine(
        SkillsUpRepository.usuarioActual,
        SkillsUpRepository.cursos,
        SkillsUpRepository.noticias
    ) { usuario, cursos, noticias ->
        val puedeVerPendientes = usuario?.rol in listOf(RolUsuario.MAESTRO, RolUsuario.ADMINISTRADOR)
        val visibles = if (puedeVerPendientes) {
            noticias
        } else {
            noticias.filter { it.aprobada }
        }
        CursosNoticiasUiState(
            usuarioActual = usuario,
            cursos = cursos,
            noticiasVisibles = visibles
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CursosNoticiasUiState()
    )

    fun alternarInscripcion(cursoId: String): String {
        val usuario = SkillsUpRepository.usuarioActual.value ?: return "Inicia sesión primero"
        val yaInscrito = SkillsUpRepository.cursos.value
            .find { it.id == cursoId }
            ?.inscritosIds
            ?.contains(usuario.id) == true

        SkillsUpRepository.alternarInscripcionCurso(cursoId, usuario.id)
        return if (yaInscrito) "Cancelaste tu inscripción al curso" else "Te inscribiste al curso"
    }

    fun publicarCurso(titulo: String, descripcion: String, fechaInicio: String): Boolean {
        val usuario = SkillsUpRepository.usuarioActual.value ?: return false
        if (titulo.isBlank() || descripcion.isBlank() || fechaInicio.isBlank()) return false

        SkillsUpRepository.publicarCurso(
            Curso(
                maestroId = usuario.id,
                maestroNombre = usuario.nombre,
                titulo = titulo.trim(),
                descripcion = descripcion.trim(),
                fechaInicio = fechaInicio.trim()
            )
        )
        return true
    }

    fun publicarNoticia(titulo: String, contenido: String): Boolean {
        val usuario = SkillsUpRepository.usuarioActual.value ?: return false
        if (titulo.isBlank() || contenido.isBlank()) return false

        val fechaHoy = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        SkillsUpRepository.publicarNoticia(
            Noticia(
                autorId = usuario.id,
                titulo = titulo.trim(),
                contenido = contenido.trim(),
                fechaPublicacion = fechaHoy,
                aprobada = usuario.rol == RolUsuario.ADMINISTRADOR
            )
        )
        return true
    }
}