package com.example.capebe.data.api

import com.example.capebe.model.EstadisticaModel
import com.example.capebe.model.InvitadoModel
import com.example.capebe.model.VueloModel
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface CapebeApi {

    @GET("api/invitados")
    suspend fun listarInvitados(): List<InvitadoModel>

    @POST("api/invitados")
    suspend fun registrarInvitado(@Body invitado: InvitadoModel): InvitadoModel

    @PUT("api/invitados/{id}")
    suspend fun actualizarInvitado(
        @Path("id") id: Long,
        @Body invitado: InvitadoModel
    ): InvitadoModel

    @DELETE("api/invitados/{id}")
    suspend fun eliminarInvitado(@Path("id") id: Long): Response<Unit>

    @GET("api/vuelos")
    suspend fun listarVuelos(): List<VueloModel>

    @POST("api/vuelos")
    suspend fun registrarVuelo(@Body vuelo: VueloModel): VueloModel

    @DELETE("api/vuelos/{id}")
    suspend fun eliminarVuelo(@Path("id") id: Long): Response<Unit>

    @GET("api/vuelos/estadisticas")
    suspend fun obtenerEstadisticas(): EstadisticaModel
}