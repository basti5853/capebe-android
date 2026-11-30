package com.example.capebe.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vuelos_locales")
data class VueloLocalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fechaJornada: String,
    val bloqueHorario: String,
    val aeronaveMatricula: String,
    val aeronaveModelo: String,
    val pilotoAlMando: String,
    val numeroTripulantes: Int,
    val horometroInicial: Double,
    val horometroFinal: Double,
    val horasConsumidas: Double
)