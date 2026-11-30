package com.example.capebe.ui.screen

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.capebe.model.InvitadoModel
import com.example.capebe.model.VueloModel
import com.example.capebe.ui.components.BadgeTipo
import com.example.capebe.ui.components.CapebeTopBar
import com.example.capebe.ui.components.ControlEmbarquePanel
import com.example.capebe.ui.components.InitialsAvatar
import com.example.capebe.ui.components.SimpleBarChart
import com.example.capebe.ui.components.StatusBadge
import com.example.capebe.ui.theme.AmbarPendiente
import com.example.capebe.ui.theme.VerdeValidado
import com.example.capebe.ui.viewmodel.OperadorViewModel
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.round

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

private data class AeronaveOpcion(
    val matricula: String,
    val modelo: String,
    val cargaMaximaKg: Double,
    val horometroBase: Double
) {
    val etiqueta: String get() = "$matricula · $modelo"
}

private fun formatearCategoriaOperador(codigo: String): String {
    return when (codigo.trim().uppercase()) {
        "BIENESTAR" -> "Bienestar BancoEstado"
        "SOCIO_CLUB" -> "Socio Club Aéreo (CAPEBE)"
        else -> codigo.ifBlank { "Socio Club Aéreo (CAPEBE)" }
    }
}

private fun horaAMinutos(hhmm: String): Int {
    if (hhmm == "00:00") return 24 * 60
    val partes = hhmm.split(":")
    val horas = partes.getOrNull(0)?.toIntOrNull() ?: 0
    val minutos = partes.getOrNull(1)?.toIntOrNull() ?: 0
    return horas * 60 + minutos
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperadorHomeScreen(
    viewModel: OperadorViewModel,
    nombreUsuario: String,
    onLogout: () -> Unit
) {
    val invitados by viewModel.invitados.collectAsState()
    val vuelos by viewModel.vuelos.collectAsState()
    val estadisticas by viewModel.estadisticas.collectAsState()

    val nombreMostrado = nombreUsuario.ifBlank { "Operador CAPEBE" }
    val context = LocalContext.current

    var tabSeleccionada by remember { mutableIntStateOf(0) } // 0: Inicio, 1: Terreno, 2: Vuelos, 3: Reportes
    var mostrarHerramientas by remember { mutableStateOf(false) }
    var mostrarDialogoLogout by remember { mutableStateOf(false) }
    var invitadoAEliminar by remember { mutableStateOf<InvitadoModel?>(null) }
    var vueloAEliminar by remember { mutableStateOf<VueloModel?>(null) }
    
    var invitadoPesoQr by remember { mutableStateOf<InvitadoModel?>(null) }
    var pesoQrInput by remember { mutableStateOf("") }

    var mostrarSelectorFecha by remember { mutableStateOf(false) }

    // Contexto aeronáutico de la jornada
    val basesDisponibles = listOf("Base Tobalaba (SCTB)", "Base Talcahuano (SCIE)")
    val condicionesPista = listOf("VFR · Operativa", "Viento Cruzado", "Espera Meteo")
    val circuitosRuta = listOf(
        "SCTB → Cordillera → SCTB",
        "SCTB → Valle Central → SCTB",
        "SCIE → Bahía Concepción → SCIE"
    )
    var baseOperativa by remember { mutableStateOf(basesDisponibles.first()) }
    var condicionPista by remember { mutableStateOf(condicionesPista.first()) }
    var rutaCircuito by remember { mutableStateOf(circuitosRuta.first()) }
    var horaUltimaSync by remember {
        mutableStateOf(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")))
    }

    // Estados Módulo 2 (Control en terreno y Escáner QR con Acceso Directo)
    var busqueda by remember { mutableStateOf("") }
    var filtroEstado by remember { mutableStateOf("TODOS") }
    var clavePasajeroSeleccionado by remember { mutableStateOf<String?>(null) }
    var rutsQrVerificados by remember { mutableStateOf(setOf<String>()) }

    val qrScannerLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
    val contenido = result.contents
        if (!contenido.isNullOrBlank()) {
            val rutDetectado = Regex("RUT:\\s*([0-9]+-[0-9Kk])", RegexOption.IGNORE_CASE)
                .find(contenido)?.groupValues?.get(1)?.uppercase()
                ?: Regex("\\b\\d{7,8}-[0-9Kk]\\b").find(contenido)?.value?.uppercase()

            if (rutDetectado != null) {
                val pasajero = invitados.firstOrNull {
                    it.rut.trim().equals(rutDetectado, ignoreCase = true)
                }
                if (pasajero != null) {
                    rutsQrVerificados = rutsQrVerificados + rutDetectado
                    pesoQrInput = if (pasajero.pesoKg > 0.0) {
                        String.format(Locale.US, "%.1f", pasajero.pesoKg)
                    } else {
                        ""
                    }
                    invitadoPesoQr = pasajero
                    horaUltimaSync = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                } else {
                    viewModel.cargarDatosOperacion()
                    Toast.makeText(
                        context,
                        "RUT $rutDetectado no encontrado, sincronizando...",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else {
                Toast.makeText(
                    context,
                    "QR no corresponde a un pase CAPEBE",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // Catálogos de la flota y tramos horarios (Módulo 3)
    val horariosDisponibles = remember {
        buildList {
            for (h in 8..23) {
                for (m in listOf(0, 15, 30, 45)) {
                    add(String.format(Locale.US, "%02d:%02d", h, m))
                }
            }
            add("00:00")
        }
    }
    val opcionesFlota = listOf(
        AeronaveOpcion("CC-AEB", "Cessna 172 Skyhawk", 240.0, 1240.0),
        AeronaveOpcion("CC-AEC", "Cessna 152", 160.0, 980.0),
        AeronaveOpcion("CC-AED", "Piper PA-28 Cherokee", 260.0, 1510.0),
        AeronaveOpcion("CC-AEF", "Cessna 182 Skylane", 310.0, 760.0),
        AeronaveOpcion("CC-AEG", "Diamond DA40", 250.0, 420.0)
    )
    val opcionesPilotos = listOf(
        "Cap. Carlos Méndez",
        "Cap. Roberto Silva",
        "Cap. Patricia Rojas",
        "Cap. Andrés Herrera",
        "Cap. Felipe Navarro"
    )
    val opcionesTripulantes = listOf("1", "2", "3", "4")

    var fecha by remember {
        mutableStateOf(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE))
    }
    var horaInicio by remember { mutableStateOf("09:00") }
    var horaTermino by remember { mutableStateOf("09:45") }
    val bloque = "$horaInicio - $horaTermino"
    var aeronaveSeleccionada by remember { mutableStateOf(opcionesFlota.first()) }
    var piloto by remember { mutableStateOf(opcionesPilotos.first()) }
    var tripulantes by remember { mutableStateOf("3") }

    // Sincronización periódica automática cada 5 segundos
    LaunchedEffect(Unit) {
        while (true) {
            viewModel.cargarDatosOperacion()
            horaUltimaSync = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            delay(5000)
        }
    }

    val totalInscritos = invitados.size
    val totalListos = invitados.count { it.consentimientoFirmado && it.pesoKg > 0.0 }
    val totalPendientes = (totalInscritos - totalListos).coerceAtLeast(0)

    // Diálogo de confirmación de cierre de sesión
    if (mostrarDialogoLogout) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoLogout = false },
            title = { Text("Cerrar sesión de Operador", fontWeight = FontWeight.Bold) },
            text = {
                Text("¿Seguro que deseas salir del panel de control en losa? Tus datos sincronizados permanecerán seguros en la nube.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialogoLogout = false
                        onLogout()
                    }
                ) {
                    Text("Salir")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoLogout = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo de Registro Directo
    invitadoPesoQr?.let { objetivoQr ->
        val pesoNum = pesoQrInput.replace(",", ".").toDoubleOrNull()
        val pesoOk = pesoNum != null && pesoNum > 0.0

        AlertDialog(
            onDismissRequest = {
                invitadoPesoQr = null
                pesoQrInput = ""
            },
            title = {
                Text(
                    text = "Registrar peso · ${objetivoQr.nombreCompleto}",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "RUT: ${objetivoQr.rut} · ${formatearCategoriaOperador(objetivoQr.categoria)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val actual = pesoQrInput.replace(",", ".").toDoubleOrNull() ?: 70.0
                                val nuevo = (actual - 1.0).coerceAtLeast(1.0)
                                pesoQrInput = String.format(Locale.US, "%.1f", nuevo)
                            }
                        ) {
                            Text("−")
                        }
                        OutlinedTextField(
                            value = pesoQrInput,
                            onValueChange = { pesoQrInput = it },
                            label = { Text("Peso (kg)") },
                            placeholder = { Text("Ej: 72.5") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                val actual = pesoQrInput.replace(",", ".").toDoubleOrNull() ?: 70.0
                                val nuevo = (actual + 1.0).coerceAtMost(250.0)
                                pesoQrInput = String.format(Locale.US, "%.1f", nuevo)
                            }
                        ) {
                            Text("+")
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pesoNum != null && pesoNum > 0.0) {
                            viewModel.actualizarPesoInvitado(objetivoQr, pesoNum)
                            Toast.makeText(
                                context,
                                "Peso registrado: ${objetivoQr.nombreCompleto} ($pesoNum kg)",
                                Toast.LENGTH_SHORT
                            ).show()
                            invitadoPesoQr = null
                            pesoQrInput = ""
                        }
                    },
                    enabled = pesoOk
                ) {
                    Text("Registrar peso", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        invitadoPesoQr = null
                        pesoQrInput = ""
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo de confirmación para eliminar pasajero
    invitadoAEliminar?.let { objetivo ->
        AlertDialog(
            onDismissRequest = { invitadoAEliminar = null },
            title = { Text("Eliminar pasajero", fontWeight = FontWeight.Bold) },
            text = {
                Text("¿Deseas eliminar a ${objetivo.nombreCompleto} (RUT ${objetivo.rut}) de la lista de embarque? Esta acción también lo borrará de Supabase.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarInvitado(objetivo) { _, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                        clavePasajeroSeleccionado = null
                        invitadoAEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = Color.White
                    )
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { invitadoAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo de confirmación para eliminar vuelo
    vueloAEliminar?.let { vueloObj ->
        AlertDialog(
            onDismissRequest = { vueloAEliminar = null },
            title = { Text("Eliminar vuelo", fontWeight = FontWeight.Bold) },
            text = {
                Text("¿Deseas eliminar el vuelo ${vueloObj.aeronaveMatricula} del horario ${vueloObj.bloqueHorario}? También desaparecerá de la vista de Invitados.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarVuelo(vueloObj) { _, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                        vueloAEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = Color.White
                    )
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { vueloAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Selector de fecha nativo Material 3 para Operaciones Aéreas
    if (mostrarSelectorFecha) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { mostrarSelectorFecha = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val fechaElegida = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            fecha = fechaElegida.format(DateTimeFormatter.ISO_LOCAL_DATE)
                        }
                        mostrarSelectorFecha = false
                    }
                ) {
                    Text("Aceptar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarSelectorFecha = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            CapebeTopBar(
                titulo = when (tabSeleccionada) {
                    0 -> "Panel de Jornada"
                    1 -> "Control en Terreno"
                    2 -> "Operaciones Aéreas"
                    else -> "Reportes"
                },
                subtitulo = when (tabSeleccionada) {
                    0 -> "$baseOperativa · Sync $horaUltimaSync"
                    1 -> "QR directo, peso y balance en losa"
                    2 -> "Flota, horario y horómetro automático"
                    else -> "Resumen para Bienestar BancoEstado"
                },
                etiquetaSuperior = nombreMostrado,
                onLogout = { mostrarDialogoLogout = true }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp
            ) {
                NavigationBarItem(
                    selected = tabSeleccionada == 0,
                    onClick = { tabSeleccionada = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                    label = { Text("Inicio") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
                NavigationBarItem(
                    selected = tabSeleccionada == 1,
                    onClick = { tabSeleccionada = 1 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Terreno") },
                    label = { Text("Terreno") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
                NavigationBarItem(
                    selected = tabSeleccionada == 2,
                    onClick = { tabSeleccionada = 2 },
                    icon = { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Vuelos") },
                    label = { Text("Vuelos") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
                NavigationBarItem(
                    selected = tabSeleccionada == 3,
                    onClick = {
                        tabSeleccionada = 3
                        viewModel.cargarDatosOperacion()
                        horaUltimaSync = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                    },
                    icon = { Icon(Icons.Default.Star, contentDescription = "Reportes") },
                    label = { Text("Reportes") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        when (tabSeleccionada) {
            // ==================== TAB 0: DASHBOARD OPERADOR ====================
            0 -> {
                val progresoEmbarque = if (totalInscritos > 0) {
                    totalListos.toFloat() / totalInscritos.toFloat()
                } else {
                    0f
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.primary,
                                                MaterialTheme.colorScheme.secondary
                                            )
                                        )
                                    )
                                    .padding(18.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Avance de embarque",
                                            color = Color.White.copy(alpha = 0.9f),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        StatusBadge(
                                            texto = condicionPista,
                                            tipo = when (condicionPista) {
                                                "VFR · Operativa" -> BadgeTipo.EXITO
                                                "Viento Cruzado" -> BadgeTipo.PENDIENTE
                                                else -> BadgeTipo.INFO
                                            }
                                        )
                                    }
                                    Text(
                                        text = "$totalListos / $totalInscritos listos",
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    LinearProgressIndicator(
                                        progress = { progresoEmbarque },
                                        color = MaterialTheme.colorScheme.tertiary,
                                        trackColor = Color.White.copy(alpha = 0.3f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                }
                            }
                        }
                    }

                    // Selector de Aeródromo y Condición de Pista
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Base Operativa y Condición de Aeródromo",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    DropdownSelectorField(
                                        label = "Base",
                                        valorActual = baseOperativa,
                                        opciones = basesDisponibles,
                                        onSeleccion = { baseOperativa = it },
                                        modifier = Modifier.weight(1f)
                                    )
                                    DropdownSelectorField(
                                        label = "Pista",
                                        valorActual = condicionPista,
                                        opciones = condicionesPista,
                                        onSeleccion = { condicionPista = it },
                                        modifier = Modifier.weight(0.9f)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            KpiMiniCard(
                                valor = totalInscritos.toString(),
                                etiqueta = "Inscritos",
                                colorValor = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.weight(1f)
                            )
                            KpiMiniCard(
                                valor = totalPendientes.toString(),
                                etiqueta = "Pendientes",
                                colorValor = AmbarPendiente,
                                modifier = Modifier.weight(1f)
                            )
                            KpiMiniCard(
                                valor = totalListos.toString(),
                                etiqueta = "Listos",
                                colorValor = VerdeValidado,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Button(
                            onClick = { tabSeleccionada = 1 },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Iniciar control de pasajeros",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OperadorTile(
                                titulo = "Pasajeros",
                                subtitulo = "$totalInscritos inscritos",
                                icon = Icons.AutoMirrored.Filled.List,
                                modifier = Modifier.weight(1f),
                                onClick = { tabSeleccionada = 1 }
                            )
                            OperadorTile(
                                titulo = "Vuelos",
                                subtitulo = "${vuelos.size} registrados",
                                icon = Icons.AutoMirrored.Filled.Send,
                                modifier = Modifier.weight(1f),
                                onClick = { tabSeleccionada = 2 }
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OperadorTile(
                                titulo = "Reportes",
                                subtitulo = "${estadisticas.totalHorasConsumidas} h",
                                icon = Icons.Default.Star,
                                modifier = Modifier.weight(1f),
                                onClick = { tabSeleccionada = 3 }
                            )
                            OperadorTile(
                                titulo = "Actualizar",
                                subtitulo = "Sync $horaUltimaSync",
                                icon = Icons.Default.Refresh,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    viewModel.cargarDatosOperacion()
                                    horaUltimaSync = LocalTime.now()
                                        .format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                                }
                            )
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Utilidades de pista",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    TextButton(onClick = { mostrarHerramientas = !mostrarHerramientas }) {
                                        Text(if (mostrarHerramientas) "Ocultar" else "Mostrar")
                                    }
                                }
                                AnimatedVisibility(
                                    visible = mostrarHerramientas,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    Column {
                                        TarjetaBateria()
                                        TarjetaLinterna()
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }

            // ==================== TAB 1: CONTROL EN TERRENO ====================
            1 -> {
                val invitadosFiltrados = invitados.filter { inv ->
                    val coincideTexto = busqueda.isBlank() ||
                        inv.nombreCompleto.contains(busqueda, ignoreCase = true) ||
                        inv.rut.contains(busqueda, ignoreCase = true)
                    val estaListo = inv.consentimientoFirmado && inv.pesoKg > 0.0
                    val coincideFiltro = when (filtroEstado) {
                        "PENDIENTES" -> !estaListo
                        "LISTOS" -> estaListo
                        else -> true
                    }
                    coincideTexto && coincideFiltro
                }

                // Peso y Balance del bloque activo (usa el vuelo más reciente si existe)
                val bloqueBalance = vuelos.firstOrNull {
                    it.aeronaveMatricula.equals(aeronaveSeleccionada.matricula, ignoreCase = true)
                }?.bloqueHorario ?: bloque
                val pasajerosBloque = invitados.filter {
                    it.bloqueHorario == bloqueBalance && it.pesoKg > 0.0
                }
                val pesoAcumuladoBloque = pasajerosBloque.sumOf { it.pesoKg }
                val capacidadMax = aeronaveSeleccionada.cargaMaximaKg
                val razonCarga = (pesoAcumuladoBloque / capacidadMax).toFloat().coerceIn(0f, 1f)
                val colorBalance by animateColorAsState(
                    targetValue = when {
                        pesoAcumuladoBloque > capacidadMax -> MaterialTheme.colorScheme.error
                        pesoAcumuladoBloque >= capacidadMax * 0.85 -> AmbarPendiente
                        else -> VerdeValidado
                    },
                    animationSpec = tween(durationMillis = 350),
                    label = "colorBalance"
                )
                val estadoBalanceTexto = when {
                    pesoAcumuladoBloque > capacidadMax -> "EXCESO DE CARGA"
                    pesoAcumuladoBloque >= capacidadMax * 0.85 -> "Cerca del límite"
                    else -> "Balance OK"
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = {
                                val opciones = ScanOptions().apply {
                                    setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                                    setPrompt("Apunta al Código QR para acceso directo a pista")
                                    setBeepEnabled(true)
                                    setOrientationLocked(false)
                                }
                                qrScannerLauncher.launch(opciones)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = "Escanear QR · Acceso Directo",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }

                    // Semáforo aeronáutico de Peso y Balance por Bloque
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.2.dp, colorBalance)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Peso y Balance (${aeronaveSeleccionada.matricula})",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Horario $bloqueBalance · ${pasajerosBloque.size} pasajero(s) pesados",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        color = colorBalance.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = estadoBalanceTexto,
                                            color = colorBalance,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { razonCarga },
                                    color = colorBalance,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${String.format(Locale.US, "%.1f", pesoAcumuladoBloque)} kg verificados",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorBalance
                                    )
                                    Text(
                                        text = "Máx: ${capacidadMax.toInt()} kg",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = busqueda,
                            onValueChange = { busqueda = it },
                            placeholder = { Text("Buscar por nombre o RUT...") },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                if (busqueda.isNotBlank()) {
                                    TextButton(onClick = { busqueda = "" }) {
                                        Text("Limpiar")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = filtroEstado == "TODOS",
                                onClick = { filtroEstado = "TODOS" },
                                label = { Text("Todos ($totalInscritos)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                            FilterChip(
                                selected = filtroEstado == "PENDIENTES",
                                onClick = { filtroEstado = "PENDIENTES" },
                                label = { Text("Pendientes ($totalPendientes)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                            FilterChip(
                                selected = filtroEstado == "LISTOS",
                                onClick = { filtroEstado = "LISTOS" },
                                label = { Text("Listos ($totalListos)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    if (invitadosFiltrados.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Text(
                                    text = "Sin pasajeros para mostrar.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp)
                                )
                            }
                        }
                    }

                    items(invitadosFiltrados) { inv ->
                        val estaListo = inv.consentimientoFirmado && inv.pesoKg > 0.0
                        val rutNormalizado = inv.rut.trim().uppercase()
                        val clavePasajero = inv.id?.toString() ?: rutNormalizado
                        val primeroConMismoRut = invitadosFiltrados.firstOrNull {
                            it.rut.trim().equals(rutNormalizado, ignoreCase = true)
                        }
                        val expandido = clavePasajeroSeleccionado == clavePasajero ||
                            (clavePasajeroSeleccionado.equals(rutNormalizado, ignoreCase = true) &&
                                primeroConMismoRut?.id == inv.id)

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    clavePasajeroSeleccionado = if (expandido) null else clavePasajero
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                width = if (expandido) 1.5.dp else 1.dp,
                                color = if (expandido) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                }
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        InitialsAvatar(nombreCompleto = inv.nombreCompleto)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = inv.nombreCompleto,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${inv.rut} · ${inv.bloqueHorario}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "${formatearCategoriaOperador(inv.categoria)} · Peso: ${inv.pesoKg} kg",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    StatusBadge(
                                        texto = if (estaListo) "Listo" else "Pendiente",
                                        tipo = if (estaListo) BadgeTipo.EXITO else BadgeTipo.PENDIENTE
                                    )
                                }

                                AnimatedVisibility(
                                    visible = expandido,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ControlEmbarquePanel(
                                            invitado = inv,
                                            qrVerificado = rutsQrVerificados.contains(rutNormalizado),
                                            onAutorizarEmbarque = { pesoValidado ->
                                                viewModel.actualizarPesoInvitado(inv, pesoValidado)
                                                Toast.makeText(
                                                    context,
                                                    "Embarque autorizado: ${inv.nombreCompleto} ($pesoValidado kg)",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                clavePasajeroSeleccionado = null
                                            }
                                        )

                                        OutlinedButton(
                                            onClick = { invitadoAEliminar = inv },
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = MaterialTheme.colorScheme.error
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Eliminar pasajero", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }

            // ==================== TAB 2: OPERACIONES AÉREAS (HORÓMETRO AUTOMÁTICO) ====================
            2 -> {
                val duracionMin = horaAMinutos(horaTermino) - horaAMinutos(horaInicio)
                val horasValidas = if (duracionMin > 0) {
                    round((duracionMin / 60.0) * 100.0) / 100.0
                } else {
                    null
                }
                val horometroInicialAuto = remember(aeronaveSeleccionada, vuelos) {
                    vuelos
                        .filter { it.aeronaveMatricula.equals(aeronaveSeleccionada.matricula, ignoreCase = true) }
                        .maxOfOrNull { it.horometroFinal }
                        ?: aeronaveSeleccionada.horometroBase
                }
                val horometroFinalAuto = horasValidas?.let {
                    round((horometroInicialAuto + it) * 100.0) / 100.0
                }
                val horometroValido = horasValidas != null && horometroFinalAuto != null

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Programar Vuelo",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    StatusBadge(
                                        texto = aeronaveSeleccionada.matricula,
                                        tipo = BadgeTipo.INFO
                                    )
                                }

                                // Fecha con calendario nativo Material 3
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = fecha,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Fecha de jornada") },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.DateRange,
                                                contentDescription = "Seleccionar fecha",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .clickable { mostrarSelectorFecha = true }
                                    )
                                }

                                // Hora de inicio y término del viaje (calcula el horómetro automáticamente)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    DropdownSelectorField(
                                        label = "Hora inicio",
                                        valorActual = horaInicio,
                                        opciones = horariosDisponibles,
                                        onSeleccion = { horaInicio = it },
                                        modifier = Modifier.weight(1f)
                                    )
                                    DropdownSelectorField(
                                        label = "Hora término",
                                        valorActual = horaTermino,
                                        opciones = horariosDisponibles,
                                        onSeleccion = { horaTermino = it },
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                DropdownSelectorField(
                                    label = "Aeronave y Modelo",
                                    valorActual = aeronaveSeleccionada.etiqueta,
                                    opciones = opcionesFlota.map { it.etiqueta },
                                    onSeleccion = { elegido ->
                                        opcionesFlota.firstOrNull { it.etiqueta == elegido }?.let {
                                            aeronaveSeleccionada = it
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                DropdownSelectorField(
                                    label = "Circuito / Ruta recreativa",
                                    valorActual = rutaCircuito,
                                    opciones = circuitosRuta,
                                    onSeleccion = { rutaCircuito = it },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    DropdownSelectorField(
                                        label = "Piloto al mando",
                                        valorActual = piloto,
                                        opciones = opcionesPilotos,
                                        onSeleccion = { piloto = it },
                                        modifier = Modifier.weight(1f)
                                    )
                                    DropdownSelectorField(
                                        label = "Trip.",
                                        valorActual = tripulantes,
                                        opciones = opcionesTripulantes,
                                        onSeleccion = { tripulantes = it },
                                        modifier = Modifier.width(96.dp)
                                    )
                                }

                                // Resumen automático de horas y horómetro de motor
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (horometroValido) {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.errorContainer
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (horometroValido) {
                                                    "Duración calculada ($bloque):"
                                                } else {
                                                    "La hora de término debe ser posterior al inicio"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (horometroValido) {
                                                    MaterialTheme.colorScheme.onTertiaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onErrorContainer
                                                }
                                            )
                                            if (horasValidas != null) {
                                                Text(
                                                    text = "${String.format(Locale.US, "%.2f", horasValidas)} hrs",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                                )
                                            }
                                        }
                                        if (horometroFinalAuto != null) {
                                            Text(
                                                text = "Horómetro automático: ${String.format(Locale.US, "%.2f", horometroInicialAuto)} → ${String.format(Locale.US, "%.2f", horometroFinalAuto)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer
                                            )
                                        }
                                    }
                                }

                                Button(
                                    onClick = {
                                        viewModel.registrarVueloYHorometro(
                                            fecha = fecha,
                                            bloque = bloque,
                                            matricula = aeronaveSeleccionada.matricula,
                                            modelo = aeronaveSeleccionada.modelo,
                                            piloto = piloto,
                                            tripulantes = tripulantes.toIntOrNull() ?: 3,
                                            hInicial = horometroInicialAuto,
                                            hFinal = horometroFinalAuto ?: horometroInicialAuto
                                        ) { _, msg ->
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    enabled = horometroValido && !viewModel.estaGuardandoVuelo,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.tertiary,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (viewModel.estaGuardandoVuelo) {
                                            "Guardando vuelo..."
                                        } else {
                                            "Guardar Registro de Vuelo"
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Bitácora de Vuelos (${vuelos.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    items(vuelos) { vuelo ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${vuelo.aeronaveMatricula} · ${vuelo.aeronaveModelo}",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        StatusBadge(
                                            texto = "${vuelo.horasConsumidas} hrs",
                                            tipo = BadgeTipo.INFO
                                        )
                                        IconButton(onClick = { vueloAEliminar = vuelo }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Eliminar vuelo",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${vuelo.pilotoAlMando} · Trip: ${vuelo.numeroTripulantes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${vuelo.fechaJornada} (${vuelo.bloqueHorario}) · Horómetro ${vuelo.horometroInicial} → ${vuelo.horometroFinal}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }

            // ==================== TAB 3: REPORTES ====================
            else -> {
                val horasPorNave = vuelos
                    .groupBy { it.aeronaveMatricula.ifBlank { "Nave" } }
                    .map { (mat, lista) -> mat to lista.sumOf { it.horasConsumidas }.toFloat() }
                    .ifEmpty {
                        listOf(
                            "Inv." to estadisticas.totalInvitados.toFloat(),
                            "Firm." to estadisticas.totalConsentimientosFirmados.toFloat(),
                            "Vuel." to estadisticas.totalVuelosRealizados.toFloat(),
                            "Naves" to estadisticas.totalAeronavesOperativas.toFloat()
                        )
                    }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ReportStatCard(
                                titulo = "Vuelos",
                                valor = estadisticas.totalVuelosRealizados.toString(),
                                subtitulo = "${estadisticas.totalAeronavesOperativas} aeronaves",
                                modifier = Modifier.weight(1f)
                            )
                            ReportStatCard(
                                titulo = "Horas de Vuelo",
                                valor = "${estadisticas.totalHorasConsumidas} h",
                                subtitulo = "Acumuladas",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ReportStatCard(
                                titulo = "Pasajeros",
                                valor = estadisticas.totalInvitados.toString(),
                                subtitulo = "Inscritos",
                                modifier = Modifier.weight(1f)
                            )
                            ReportStatCard(
                                titulo = "Firmados",
                                valor = estadisticas.totalConsentimientosFirmados.toString(),
                                subtitulo = "Consentimientos",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = if (vuelos.isNotEmpty())
                                        "Horas por aeronave"
                                    else
                                        "Indicadores de jornada",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                SimpleBarChart(
                                    datos = horasPorNave,
                                    colorBarra = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    val resumenTexto = buildString {
                                        appendLine("REPORTE DE JORNADA - CAPEBE")
                                        appendLine("Base Operativa: $baseOperativa ($condicionPista)")
                                        appendLine("Circuito / Ruta: $rutaCircuito")
                                        appendLine("Fecha: $fecha")
                                        appendLine("Operador a cargo: $nombreMostrado")
                                        appendLine("-----------------------------")
                                        appendLine("Pasajeros inscritos: ${estadisticas.totalInvitados}")
                                        appendLine("Consentimientos DGAC firmados: ${estadisticas.totalConsentimientosFirmados}")
                                        appendLine("Pasajeros autorizados en losa: $totalListos")
                                        appendLine("Vuelos ejecutados: ${estadisticas.totalVuelosRealizados}")
                                        appendLine("Aeronaves operativas: ${estadisticas.totalAeronavesOperativas}")
                                        appendLine("Horas de vuelo consumidas: ${estadisticas.totalHorasConsumidas} hrs")
                                        appendLine("-----------------------------")
                                        append("Consolidado oficial para Gerencia de Bienestar BancoEstado")
                                    }
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Reporte Jornada CAPEBE - $fecha")
                                        putExtra(Intent.EXTRA_TEXT, resumenTexto)
                                    }
                                    context.startActivity(
                                        Intent.createChooser(shareIntent, "Compartir reporte de jornada")
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Compartir Reporte (Bienestar)", fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    viewModel.cargarDatosOperacion()
                                    horaUltimaSync = LocalTime.now()
                                        .format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Actualizar Reporte", fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DropdownSelectorField(
    label: String,
    valorActual: String,
    opciones: List<String>,
    onSeleccion: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = valorActual,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Desplegar $label",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { expandido = true }
        )
        DropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        onSeleccion(opcion)
                        expandido = false
                    }
                )
            }
        }
    }
}

@Composable
private fun KpiMiniCard(
    valor: String,
    etiqueta: String,
    colorValor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = valor,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = colorValor
            )
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OperadorTile(
    titulo: String,
    subtitulo: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.tertiaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ReportStatCard(
    titulo: String,
    valor: String,
    subtitulo: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = valor,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}