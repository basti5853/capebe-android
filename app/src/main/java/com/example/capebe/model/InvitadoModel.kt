package com.example.capebe.model

data class InvitadoModel(
    val id: Long? = null,
    val rut: String = "",
    val nombreCompleto: String = "",
    val categoria: String = "SOCIO_CLUB", // socio_club o bienestar
    val pesoKg: Double = 0.0,
    val bloqueHorario: String = "09:00 - 10:00",
    val consentimientoFirmado: Boolean = false,
    val firmaTrazo: String = ""
)