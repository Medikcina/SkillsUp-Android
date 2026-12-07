package com.example.skillsup.ui.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import com.example.skillsup.data.model.RolUsuario
import com.example.skillsup.data.repository.SkillsUpRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AuthUiState(
    val nombre: String = "",
    val correo: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val rolSeleccionado: RolUsuario = RolUsuario.ALUMNO,
    val errorCorreo: String? = null,
    val errorPassword: String? = null,
    val errorGeneral: String? = null
)

class AuthViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onNombreChange(valor: String) {
        _uiState.update { it.copy(nombre = valor, errorGeneral = null) }
    }

    fun onCorreoChange(valor: String) {
        val error = when {
            valor.isBlank() -> null
            !Patterns.EMAIL_ADDRESS.matcher(valor.trim()).matches() ->
                "Ingresa un correo institucional válido (ej. usuario@uas.edu.mx)"
            else -> null
        }
        _uiState.update { it.copy(correo = valor, errorCorreo = error, errorGeneral = null) }
    }

    fun onPasswordChange(valor: String) {
        val error = if (valor.isNotEmpty() && valor.length < 6) {
            "Mínimo 6 caracteres"
        } else {
            null
        }
        _uiState.update { it.copy(password = valor, errorPassword = error, errorGeneral = null) }
    }

    fun togglePasswordVisible() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun onRolChange(rol: RolUsuario) {
        _uiState.update { it.copy(rolSeleccionado = rol) }
    }

    fun iniciarSesion(onSuccess: () -> Unit) {
        val estado = _uiState.value
        if (estado.correo.isBlank() || estado.errorCorreo != null) {
            _uiState.update { it.copy(errorCorreo = "Ingresa un correo válido") }
            return
        }
        if (estado.password.isBlank()) {
            _uiState.update { it.copy(errorPassword = "Ingresa tu contraseña") }
            return
        }

        val resultado = SkillsUpRepository.login(estado.correo, estado.password)
        resultado.onSuccess {
            limpiarErrores()
            onSuccess()
        }.onFailure { err ->
            _uiState.update { it.copy(errorGeneral = err.message) }
        }
    }

    fun accesoRapido(correoDemo: String, onSuccess: () -> Unit) {
        val resultado = SkillsUpRepository.login(correoDemo, "123456")
        resultado.onSuccess {
            limpiarErrores()
            onSuccess()
        }.onFailure { err ->
            _uiState.update { it.copy(errorGeneral = err.message) }
        }
    }

    fun registrar(onSuccess: () -> Unit) {
        val estado = _uiState.value
        if (estado.nombre.isBlank()) {
            _uiState.update { it.copy(errorGeneral = "Ingresa tu nombre completo") }
            return
        }
        if (estado.correo.isBlank() || estado.errorCorreo != null) {
            _uiState.update { it.copy(errorCorreo = "Ingresa un correo institucional válido") }
            return
        }
        if (estado.password.length < 6) {
            _uiState.update { it.copy(errorPassword = "La contraseña debe tener al menos 6 caracteres") }
            return
        }

        val resultado = SkillsUpRepository.registrarUsuario(
            nombre = estado.nombre,
            correo = estado.correo,
            password = estado.password,
            rol = estado.rolSeleccionado
        )
        resultado.onSuccess {
            limpiarErrores()
            onSuccess()
        }.onFailure { err ->
            _uiState.update { it.copy(errorGeneral = err.message) }
        }
    }

    private fun limpiarErrores() {
        _uiState.update { it.copy(errorCorreo = null, errorPassword = null, errorGeneral = null) }
    }
}