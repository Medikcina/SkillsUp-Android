package com.example.skillsup.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillsup.data.model.Asesoria
import com.example.skillsup.data.model.Noticia
import com.example.skillsup.data.model.RegistroHoras
import com.example.skillsup.data.model.Usuario
import com.example.skillsup.data.repository.SkillsUpRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class AdminHorasUiState(
    val usuarioActual: Usuario? = null,
    val usuarios: List<Usuario> = emptyList(),
    val asesorias: List<Asesoria> = emptyList(),
    val noticias: List<Noticia> = emptyList(),
    val registrosHoras: List<RegistroHoras> = emptyList()
)

class AdminHorasViewModel : ViewModel() {

    val uiState: StateFlow<AdminHorasUiState> = combine(
        SkillsUpRepository.usuarioActual,
        SkillsUpRepository.usuarios,
        SkillsUpRepository.asesorias,
        SkillsUpRepository.noticias,
        SkillsUpRepository.registrosHoras
    ) { actual, usuarios, asesorias, noticias, horas ->
        AdminHorasUiState(
            usuarioActual = actual,
            usuarios = usuarios,
            asesorias = asesorias,
            noticias = noticias,
            registrosHoras = horas
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AdminHorasUiState()
    )

    fun verificarHoras(registroId: String) {
        SkillsUpRepository.verificarHoras(registroId)
    }

    fun moderarNoticia(noticiaId: String, aprobada: Boolean) {
        SkillsUpRepository.moderarNoticia(noticiaId, aprobada)
    }

    fun eliminarNoticia(noticiaId: String) {
        SkillsUpRepository.eliminarNoticia(noticiaId)
    }

    fun alternarEstadoUsuario(usuarioId: String) {
        SkillsUpRepository.alternarEstadoUsuario(usuarioId)
    }
}