package com.example.capebe.repository

import com.example.capebe.data.api.RetrofitCapebe
import com.example.capebe.model.EstadisticaModel
import com.example.capebe.model.InvitadoModel
import com.example.capebe.model.VueloModel

open class CapebeRepository {

    open suspend fun obtenerInvitados(): List<InvitadoModel> {
        return RetrofitCapebe.api.listarInvitados()
    }

    open suspend fun guardarInvitado(invitado: InvitadoModel): InvitadoModel {
        return RetrofitCapebe.api.registrarInvitado(invitado)
    }

    open suspend fun actualizarInvitado(id: Long, invitado: InvitadoModel): InvitadoModel {
        return RetrofitCapebe.api.actualizarInvitado(id, invitado)
    }

    open suspend fun eliminarInvitado(id: Long) {
        val respuesta = RetrofitCapebe.api.eliminarInvitado(id)
        if (!respuesta.isSuccessful) {
            throw Exception("No se pudo eliminar el pasajero (HTTP ${respuesta.code()})")
        }
    }

    open suspend fun obtenerVuelos(): List<VueloModel> {
        return RetrofitCapebe.api.listarVuelos()
    }

    open suspend fun guardarVuelo(vuelo: VueloModel): VueloModel {
        return RetrofitCapebe.api.registrarVuelo(vuelo)
    }

    open suspend fun eliminarVuelo(id: Long) {
        val respuesta = RetrofitCapebe.api.eliminarVuelo(id)
        if (!respuesta.isSuccessful) {
            throw Exception("No se pudo eliminar el vuelo (HTTP ${respuesta.code()})")
        }
    }

    open suspend fun obtenerEstadisticas(): EstadisticaModel {
        return RetrofitCapebe.api.obtenerEstadisticas()
    }
}