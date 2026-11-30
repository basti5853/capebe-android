package com.example.capebe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capebe.model.InvitadoModel
import com.example.capebe.model.VueloModel
import com.example.capebe.repository.CapebeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

open class InvitadoViewModel(
    private val repository: CapebeRepository = CapebeRepository()
) : ViewModel() {

    private val regexRut = Regex("^\\d{7,8}-[0-9K]$")

    private val _invitados = MutableStateFlow<List<InvitadoModel>>(emptyList())
    val invitados: StateFlow<List<InvitadoModel>> = _invitados

    private val _vuelos = MutableStateFlow<List<VueloModel>>(emptyList())
    val vuelos: StateFlow<List<VueloModel>> = _vuelos

    var rut by mutableStateOf("")
        private set
    var rutError by mutableStateOf<String?>(null)
        private set
    var nombreCompleto by mutableStateOf("")
        private set
    var categoria by mutableStateOf("SOCIO_CLUB")
        private set
    var bloqueHorario by mutableStateOf("")
        private set
    var firmaTrazo by mutableStateOf("")
        private set
    var mensajeEstado by mutableStateOf<String?>(null)
        private set
    var estaGuardando by mutableStateOf(false)
        private set

    init {
        cargarInvitados()
    }

    private fun normalizarTexto(texto: String): String =
        texto.trim().replace(Regex("\\s+"), " ").uppercase()

    private fun validarModulo11(rutLimpio: String): Boolean {
        if (!regexRut.matches(rutLimpio)) return false
        val partes = rutLimpio.split("-")
        val cuerpo = partes[0]
        val dvIngresado = partes[1]

        var suma = 0
        var multiplicador = 2
        for (i in cuerpo.length - 1 downTo 0) {
            suma += (cuerpo[i] - '0') * multiplicador
            multiplicador = if (multiplicador == 7) 2 else multiplicador + 1
        }

        val resto = 11 - (suma % 11)
        val dvEsperado = when (resto) {
            11 -> "0"
            10 -> "K"
            else -> resto.toString()
        }
        return dvIngresado == dvEsperado
    }

    fun verificarDuplicado(
        rutConsultar: String = rut,
        nombreConsultar: String = nombreCompleto
    ): String? {
        val rutNorm = rutConsultar.trim().uppercase()
        val nombreNorm = normalizarTexto(nombreConsultar)

        val existeRut = rutNorm.isNotBlank() && _invitados.value.any {
            it.rut.trim().uppercase() == rutNorm
        }
        if (existeRut) {
            return "El RUT $rutNorm ya está registrado en la jornada"
        }

        val existeNombre = nombreNorm.isNotBlank() && _invitados.value.any {
            normalizarTexto(it.nombreCompleto) == nombreNorm
        }
        if (existeNombre) {
            return "El pasajero '${nombreConsultar.trim()}' ya tiene una inscripción activa"
        }
        return null
    }

    fun onRutChange(valor: String) {
        val limpio = valor
            .uppercase()
            .replace(".", "")
            .replace(" ", "")
            .filter { it.isDigit() || it == '-' || it == 'K' }
            .take(10)
        rut = limpio
        rutError = when {
            limpio.isEmpty() -> null
            !regexRut.matches(limpio) -> "Usa solo números y guión verificador (Ej: 12345678-5)"
            !validarModulo11(limpio) -> "Dígito verificador inválido según Módulo 11"
            _invitados.value.any { it.rut.trim().uppercase() == limpio } -> "Este RUT ya se encuentra registrado"
            else -> null
        }
    }

    fun esRutValido(): Boolean {
        val limpio = rut.trim().uppercase()
        val formatoOk = regexRut.matches(limpio)
        val dvOk = formatoOk && validarModulo11(limpio)
        val repetido = dvOk && _invitados.value.any { it.rut.trim().uppercase() == limpio }
        rutError = when {
            !formatoOk -> "Formato obligatorio: números y guión verificador (Ej: 12345678-5)"
            !dvOk -> "El dígito verificador del RUT no es válido"
            repetido -> "Este RUT ya se encuentra registrado"
            else -> null
        }
        return dvOk && !repetido
    }

    fun onNombreChange(valor: String) { nombreCompleto = valor }
    fun onCategoriaChange(valor: String) { categoria = valor }
    fun onBloqueChange(valor: String) { bloqueHorario = valor }
    fun onFirmaChange(valor: String) { firmaTrazo = valor }

    fun cargarInvitados(onSincronizado: ((Int, Int) -> Unit)? = null) {
        viewModelScope.launch {
            try {
                val invitadosRemotos = repository.obtenerInvitados()
                val vuelosRemotos = repository.obtenerVuelos()
                _invitados.value = invitadosRemotos
                _vuelos.value = vuelosRemotos
                onSincronizado?.invoke(vuelosRemotos.size, invitadosRemotos.size)
            } catch (_: Exception) {
                mensajeEstado = "Modo local activo"
                onSincronizado?.invoke(-1, -1)
            }
        }
    }

    fun eliminarInvitado(
        invitado: InvitadoModel,
        onResultado: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            try {
                val id = invitado.id
                if (id != null) {
                    repository.eliminarInvitado(id)
                }
                _invitados.value = _invitados.value.filterNot {
                    if (id != null && it.id != null) it.id == id else it.rut.equals(invitado.rut, ignoreCase = true)
                }
                val msg = "Registro eliminado: ${invitado.nombreCompleto}"
                mensajeEstado = msg
                onResultado(true, msg)
            } catch (e: Exception) {
                val msg = e.message ?: "Error al eliminar el registro"
                mensajeEstado = msg
                onResultado(false, msg)
            }
        }
    }

    fun registrarInscripcionYFirma(
        onError: (String) -> Unit = {},
        onConfirmado: (InvitadoModel) -> Unit
    ) {
        if (estaGuardando) return

        if (nombreCompleto.isBlank()) {
            val msg = "Ingresa el nombre completo del pasajero"
            mensajeEstado = msg
            onError(msg)
            return
        }
        if (!esRutValido()) {
            val msg = rutError ?: "RUT inválido"
            mensajeEstado = msg
            onError(msg)
            return
        }
        val errorDuplicado = verificarDuplicado()
        if (errorDuplicado != null) {
            mensajeEstado = errorDuplicado
            onError(errorDuplicado)
            return
        }
        if (bloqueHorario.isBlank()) {
            val msg = "Debes seleccionar un vuelo programado por el Operador"
            mensajeEstado = msg
            onError(msg)
            return
        }
        if (firmaTrazo.isBlank()) {
            val msg = "Debes firmar el consentimiento antes de confirmar"
            mensajeEstado = msg
            onError(msg)
            return
        }

        val nuevo = InvitadoModel(
            rut = rut.trim().uppercase(),
            nombreCompleto = nombreCompleto.trim().replace(Regex("\\s+"), " "),
            categoria = categoria,
            pesoKg = 0.0,
            bloqueHorario = bloqueHorario,
            consentimientoFirmado = true,
            firmaTrazo = firmaTrazo
        )

        estaGuardando = true
        viewModelScope.launch {
            try {
                val guardado = repository.guardarInvitado(nuevo)
                _invitados.value = _invitados.value + guardado
                mensajeEstado = "Inscripción confirmada y sincronizada"
                rut = ""
                rutError = null
                nombreCompleto = ""
                firmaTrazo = ""
                onConfirmado(guardado)
            } catch (e: HttpException) {
                val msg = if (e.code() == 409) {
                    cargarInvitados()
                    "Ya existe un pasajero registrado con ese RUT o nombre"
                } else {
                    "Error del servidor (HTTP ${e.code()})"
                }
                mensajeEstado = msg
                onError(msg)
            } catch (_: Exception) {
                val msg = "No se pudo confirmar con Render. Sincroniza antes de reintentar."
                mensajeEstado = msg
                cargarInvitados()
                onError(msg)
            } finally {
                estaGuardando = false
            }
        }
    }
}