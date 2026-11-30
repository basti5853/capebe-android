package com.example.capebe.model

data class RegisterUiState(
    val nombre: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val rol: String = "INVITADO", // invitado o operador
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)