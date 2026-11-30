package com.example.capebe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capebe.model.EstadisticaModel
import com.example.capebe.model.InvitadoModel
import com.example.capebe.model.VueloModel
import com.example.capebe.repository.CapebeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

open class OperadorViewModel(
    private val repository: CapebeRepository = CapebeRepository()
) : ViewModel() {

    protected val _invitados = MutableStateFlow<List<InvitadoModel>>(emptyList())
    open val invitados: StateFlow<List<InvitadoModel>> = _invitados

    protected val _vuelos = MutableStateFlow<List<VueloModel>>(emptyList())
    open val vuelos: StateFlow<List<VueloModel>> = _vuelos

    protected val _estadisticas = MutableStateFlow(EstadisticaModel())
    open val estadisticas: StateFlow<EstadisticaModel> = _estadisticas

    var mensajeOperador by mutableStateOf<String?>(null)
        private set
    var estaGuardandoVuelo by mutableStateOf(false)
        private set

    fun cargarDatosOperacion() {
        viewModelScope.launch {
            try {
                _invitados.value = repository.obtenerInvitados()
                _vuelos.value = repository.obtenerVuelos()
                _estadisticas.value = repository.obtenerEstadisticas()
                mensajeOperador = "Datos sincronizados con Supabase"
            } catch (_: Exception) {
                mensajeOperador = "Operando en modo contingencia en losa"
            }
        }
    }

    fun actualizarPesoInvitado(invitado: InvitadoModel, nuevoPeso: Double) {
        val actualizado = invitado.copy(pesoKg = nuevoPeso)
        viewModelScope.launch {
            try {
                val id = invitado.id
                if (id != null) {
                    repository.actualizarInvitado(id, actualizado)
                }
                _invitados.value = _invitados.value.map {
                    val mismoRegistro = if (id != null && it.id != null) {
                        it.id == id
                    } else {
                        it.rut.equals(invitado.rut, ignoreCase = true)
                    }
                    if (mismoRegistro) actualizado else it
                }
                mensajeOperador = "Peso verificado (${nuevoPeso} kg) para ${invitado.nombreCompleto}"
            } catch (_: Exception) {
                mensajeOperador = "No se pudo sincronizar el peso en el servidor"
            }
        }
    }

    fun eliminarInvitado(invitado: InvitadoModel, onResultado: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            try {
                val id = invitado.id
                if (id != null) {
                    repository.eliminarInvitado(id)
                }
                _invitados.value = _invitados.value.filterNot {
                    if (id != null && it.id != null) it.id == id else it.rut.equals(invitado.rut, ignoreCase = true)
                }
                try {
                    _estadisticas.value = repository.obtenerEstadisticas()
                } catch (_: Exception) {
                    recalcularEstadisticasLocales()
                }
                val msg = "Pasajero eliminado: ${invitado.nombreCompleto}"
                mensajeOperador = msg
                onResultado(true, msg)
            } catch (e: Exception) {
                val msg = e.message ?: "Error al eliminar pasajero"
                mensajeOperador = msg
                onResultado(false, msg)
            }
        }
    }

    fun eliminarVuelo(vuelo: VueloModel, onResultado: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            try {
                val id = vuelo.id
                if (id != null) {
                    repository.eliminarVuelo(id)
                }
                _vuelos.value = _vuelos.value.filterNot {
                    if (id != null && it.id != null) it.id == id else (
                        it.aeronaveMatricula == vuelo.aeronaveMatricula &&
                        it.bloqueHorario == vuelo.bloqueHorario &&
                        it.fechaJornada == vuelo.fechaJornada
                    )
                }
                try {
                    _estadisticas.value = repository.obtenerEstadisticas()
                } catch (_: Exception) {
                    recalcularEstadisticasLocales()
                }
                val msg = "Vuelo eliminado: ${vuelo.aeronaveMatricula} (${vuelo.bloqueHorario})"
                mensajeOperador = msg
                onResultado(true, msg)
            } catch (e: Exception) {
                val msg = e.message ?: "Error al eliminar vuelo"
                mensajeOperador = msg
                onResultado(false, msg)
            }
        }
    }

    fun registrarVueloYHorometro(
        fecha: String,
        bloque: String,
        matricula: String,
        modelo: String,
        piloto: String,
        tripulantes: Int,
        hInicial: Double,
        hFinal: Double,
        onResultado: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        if (estaGuardandoVuelo) return

        if (fecha.isBlank() || piloto.isBlank() || hFinal <= hInicial) {
            val msg = "Verifica fecha, piloto y que la hora de término sea mayor a la de inicio"
            mensajeOperador = msg
            onResultado(false, msg)
            return
        }

        val matNorm = matricula.trim().uppercase()
        val bloqueNorm = bloque.trim()
        val existeDuplicado = _vuelos.value.any {
            it.aeronaveMatricula.trim().equals(matNorm, ignoreCase = true) &&
            it.bloqueHorario.trim().equals(bloqueNorm, ignoreCase = true)
        }
        if (existeDuplicado) {
            val msg = "Ya existe un vuelo para $matNorm en el horario $bloqueNorm"
            mensajeOperador = msg
            onResultado(false, msg)
            return
        }

        val horas = kotlin.math.round((hFinal - hInicial) * 100.0) / 100.0
        val nuevoVuelo = VueloModel(
            fechaJornada = fecha,
            bloqueHorario = bloqueNorm,
            aeronaveMatricula = matNorm,
            aeronaveModelo = modelo,
            pilotoAlMando = piloto,
            numeroTripulantes = tripulantes,
            horometroInicial = hInicial,
            horometroFinal = hFinal,
            horasConsumidas = horas
        )

        estaGuardandoVuelo = true
        viewModelScope.launch {
            try {
                val guardado = repository.guardarVuelo(nuevoVuelo)
                _vuelos.value = listOf(guardado) + _vuelos.value
                _estadisticas.value = repository.obtenerEstadisticas()
                val msg = "Vuelo $matNorm ($horas hrs) registrado"
                mensajeOperador = msg
                onResultado(true, msg)
            } catch (e: HttpException) {
                val msg = if (e.code() == 409) {
                    cargarDatosOperacion()
                    "Ya existe un vuelo para $matNorm en el horario $bloqueNorm"
                } else {
                    "Error al guardar vuelo (HTTP ${e.code()})"
                }
                mensajeOperador = msg
                onResultado(false, msg)
            } catch (_: Exception) {
                val msg = "Sin conexión con Render para guardar el vuelo"
                mensajeOperador = msg
                onResultado(false, msg)
            } finally {
                estaGuardandoVuelo = false
            }
        }
    }

    private fun recalcularEstadisticasLocales() {
        val totalInv = _invitados.value.size
        val firmados = _invitados.value.count { it.consentimientoFirmado }
        val totalVuelos = _vuelos.value.size
        val horas = _vuelos.value.sumOf { it.horasConsumidas }
        val naves = _vuelos.value.map { it.aeronaveMatricula }.distinct().size
        _estadisticas.value = EstadisticaModel(
            totalInvitados = totalInv,
            totalConsentimientosFirmados = firmados,
            totalVuelosRealizados = totalVuelos,
            totalHorasConsumidas = horas,
            totalAeronavesOperativas = naves
        )
    }
}