package com.example.capebe.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.capebe.data.local.AppDatabase
import com.example.capebe.data.local.UsuarioEntity
import com.example.capebe.model.RegisterUiState
import com.example.capebe.model.RolesAutorizados
import kotlinx.coroutines.launch

class RegisterViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioDao = AppDatabase.getDatabase(application).usuarioDao()

    var uiState by mutableStateOf(RegisterUiState())
        private set

    fun onNombreChange(nombre: String) {
        uiState = uiState.copy(nombre = nombre, errorMessage = null)
    }

    fun onEmailChange(email: String) {
        uiState = uiState.copy(email = email, errorMessage = null)
    }

    fun onPasswordChange(password: String) {
        uiState = uiState.copy(password = password, errorMessage = null)
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        uiState = uiState.copy(confirmPassword = confirmPassword, errorMessage = null)
    }

    fun onRolChange(rol: String) {
        uiState = uiState.copy(errorMessage = null)
    }

    fun registrarUsuario(onSuccess: () -> Unit) {
        val nombre = uiState.nombre.trim()
        val email = uiState.email.trim().lowercase()
        val password = uiState.password.trim()
        val confirmPassword = uiState.confirmPassword.trim()

        if (nombre.isBlank() || email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            uiState = uiState.copy(errorMessage = "Completa todos los campos")
            return
        }

        if (!email.contains("@") || !email.contains(".")) {
            uiState = uiState.copy(errorMessage = "Ingresa un correo electrónico válido")
            return
        }

        if (password.length < 4) {
            uiState = uiState.copy(errorMessage = "La contraseña debe tener al menos 4 caracteres")
            return
        }

        if (password != confirmPassword) {
            uiState = uiState.copy(errorMessage = "Las contraseñas no coinciden")
            return
        }

        val esOperador = RolesAutorizados.esCorreoOperador(email)
        if (esOperador && password != RolesAutorizados.CLAVE_OPERADOR_AUTORIZADA) {
            uiState = uiState.copy(
                errorMessage = "Contraseña inválida para cuenta de operador"
            )
            return
        }

        viewModelScope.launch {
            val existente = usuarioDao.obtenerPorEmail(email)
            if (existente != null) {
                uiState = uiState.copy(errorMessage = "El correo ya está registrado")
                return@launch
            }

            val rolInterno = RolesAutorizados.obtenerRolParaCorreo(email)

            val nuevoUsuario = UsuarioEntity(
                nombre = nombre,
                email = email,
                password = password,
                rol = rolInterno
            )
            usuarioDao.insertarUsuario(nuevoUsuario)
            uiState = RegisterUiState(isSuccess = true)
            onSuccess()
        }
    }
}