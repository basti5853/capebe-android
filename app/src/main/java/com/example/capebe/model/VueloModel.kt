package com.example.capebe.model

data class VueloModel(
    val id: Long? = null,
    val fechaJornada: String = "",
    val bloqueHorario: String = "",
    val aeronaveMatricula: String = "CC-AEB",
    val aeronaveModelo: String = "Cessna 172",
    val pilotoAlMando: String = "",
    val numeroTripulantes: Int = 3,
    val horometroInicial: Double = 0.0,
    val horometroFinal: Double = 0.0,
    val horasConsumidas: Double = 0.0
)