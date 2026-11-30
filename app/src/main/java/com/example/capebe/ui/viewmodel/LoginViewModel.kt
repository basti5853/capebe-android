package com.example.capebe.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.capebe.data.local.AppDatabase
import com.example.capebe.model.LoginUiState
import com.example.capebe.model.RolesAutorizados
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioDao = AppDatabase.getDatabase(application).usuarioDao()

    var uiState by mutableStateOf(LoginUiState())
        private set

    var nombreUsuarioActual by mutableStateOf("")
        private set

    fun onEmailChange(email: String) {
        uiState = uiState.copy(email = email, errorMessage = null)
    }

    fun onPasswordChange(password: String) {
        uiState = uiState.copy(password = password, errorMessage = null)
    }

    fun login(onSuccess: (String) -> Unit) {
        val email = uiState.email.trim().lowercase()
        val password = uiState.password.trim()

        if (email.isBlank() || password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Todos los campos son obligatorios")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val usuario = usuarioDao.login(email, password)
            if (usuario != null) {
                val rolSeguro = RolesAutorizados.obtenerRolParaCorreo(usuario.email)
                if (rolSeguro == "OPERADOR" && password != RolesAutorizados.CLAVE_OPERADOR_AUTORIZADA) {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = "Credenciales de operador inválidas"
                    )
                    return@launch
                }
                nombreUsuarioActual = usuario.nombre.trim()
                uiState = uiState.copy(isLoading = false)
                onSuccess(rolSeguro)
            } else {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = "Credenciales incorrectas o usuario no registrado"
                )
            }
        }
    }

    fun limpiarEstado() {
        uiState = LoginUiState()
        nombreUsuarioActual = ""
    }
}