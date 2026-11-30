package com.example.capebe.ui.screen

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.capebe.model.InvitadoModel
import com.example.capebe.model.VueloModel
import com.example.capebe.ui.components.BadgeTipo
import com.example.capebe.ui.components.CapebeTopBar
import com.example.capebe.ui.components.FirmaCanvasCard
import com.example.capebe.ui.components.InitialsAvatar
import com.example.capebe.ui.components.QrCodeCanvas
import com.example.capebe.ui.components.StatusBadge
import com.example.capebe.ui.components.StepProgressBar
import com.example.capebe.ui.theme.AmbarPendiente
import com.example.capebe.ui.theme.VerdeFondoSuave
import com.example.capebe.ui.theme.VerdeValidado
import com.example.capebe.ui.viewmodel.InvitadoViewModel
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

private data class InfoVueloPase(
    val codigoPase: String,
    val aeronave: String,
    val matricula: String,
    val piloto: String,
    val fecha: String,
    val bloque: String,
    val base: String
)

private fun formatearCategoriaOficial(codigo: String): String {
    return when (codigo.trim().uppercase()) {
        "BIENESTAR" -> "Bienestar BancoEstado"
        "SOCIO_CLUB" -> "Socio Club Aéreo (CAPEBE)"
        else -> codigo.ifBlank { "Socio Club Aéreo (CAPEBE)" }
    }
}

private fun claveUnicaVuelo(vuelo: VueloModel): String {
    return "${vuelo.id}-${vuelo.fechaJornada}-${vuelo.bloqueHorario}-${vuelo.aeronaveMatricula}"
}

private fun generarInfoVueloParaPase(
    invitado: InvitadoModel,
    vuelos: List<VueloModel>
): InfoVueloPase {
    val vueloBloque = vuelos.firstOrNull {
        it.bloqueHorario.equals(invitado.bloqueHorario, ignoreCase = true)
    }
    val sufijo = (abs("${invitado.rut}-${invitado.bloqueHorario}".hashCode()) % 9000) + 1000

    return InfoVueloPase(
        codigoPase = "CAP-$sufijo",
        aeronave = vueloBloque?.aeronaveModelo ?: "Por asignar en losa",
        matricula = vueloBloque?.aeronaveMatricula ?: "CAPEBE",
        piloto = vueloBloque?.pilotoAlMando?.ifBlank { "Piloto de turno" } ?: "Piloto de turno",
        fecha = vueloBloque?.fechaJornada ?: "Jornada Activa CAPEBE",
        bloque = invitado.bloqueHorario,
        base = "Aeródromo Tobalaba"
    )
}

private fun vibrarConfirmacion(context: Context, duracionMs: Long) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            manager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        vibrator.vibrate(
            VibrationEffect.createOneShot(duracionMs, VibrationEffect.DEFAULT_AMPLITUDE)
        )
    } catch (_: Exception) { }
}

@Composable
fun InvitadoHomeScreen(
    viewModel: InvitadoViewModel,
    nombreUsuario: String,
    onLogout: () -> Unit
) {
    val listaInvitados by viewModel.invitados.collectAsState()
    val listaVuelos by viewModel.vuelos.collectAsState()
    val context = LocalContext.current

    val nombreMostrado = nombreUsuario.ifBlank { "Usuario CAPEBE" }

    var tabSeleccionada by remember { mutableIntStateOf(0) } // 0: Inicio, 1: Inscribirme, 2: Mi Pase
    var pasoInscripcion by remember { mutableIntStateOf(1) } // 1: Datos, 2: Firma, 3: Éxito
    var aceptaTerminos by remember { mutableStateOf(true) }
    var ultimoInscrito by remember { mutableStateOf<InvitadoModel?>(null) }
    var idPaseActivo by remember { mutableStateOf<Long?>(null) }
    var rutPaseActivo by remember { mutableStateOf<String?>(null) }
    var claveVueloSeleccionado by remember { mutableStateOf<String?>(null) }
    var invitadoAEliminar by remember { mutableStateOf<InvitadoModel?>(null) }
    var mostrarDialogoLogout by remember { mutableStateOf(false) }
    var horaUltimaSync by remember {
        mutableStateOf(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")))
    }

    // Mantiene seleccionado solo un vuelo real creado por el Operador
    LaunchedEffect(listaVuelos) {
        if (listaVuelos.isNotEmpty()) {
            val clavesDisponibles = listaVuelos.map { claveUnicaVuelo(it) }
            if (claveVueloSeleccionado == null || claveVueloSeleccionado !in clavesDisponibles) {
                val primero = listaVuelos.first()
                claveVueloSeleccionado = claveUnicaVuelo(primero)
                viewModel.onBloqueChange(primero.bloqueHorario)
            }
        } else {
            claveVueloSeleccionado = null
            viewModel.onBloqueChange("")
        }
    }

    // Refresco automático cada 5 segundos
    LaunchedEffect(Unit) {
        while (true) {
            viewModel.cargarInvitados()
            horaUltimaSync = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            delay(5000)
        }
    }

    fun sincronizarManual() {
        viewModel.cargarInvitados { cantVuelos, _ ->
            horaUltimaSync = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            val msg = if (cantVuelos >= 0) {
                "Sincronizado · $cantVuelos vuelo(s) programado(s) disponibles"
            } else {
                "Sin conexión con Render en este momento"
            }
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    val paseActual = remember(idPaseActivo, rutPaseActivo, ultimoInscrito, listaInvitados) {
        val porId = idPaseActivo?.let { idBuscado ->
            listaInvitados.firstOrNull { it.id == idBuscado }
        }
        if (porId != null) {
            porId
        } else {
            val rutObjetivo = rutPaseActivo ?: ultimoInscrito?.rut
            if (rutObjetivo != null) {
                listaInvitados.lastOrNull { it.rut.equals(rutObjetivo, ignoreCase = true) }
                    ?: ultimoInscrito
            } else {
                listaInvitados.lastOrNull()
            }
        }
    }

    val estaAutorizadoLosa = paseActual != null &&
        paseActual.consentimientoFirmado &&
        paseActual.pesoKg > 0.0

    val clavePaseActual = paseActual?.id?.toString() ?: paseActual?.rut
    var yaAutorizadoAntes by remember(clavePaseActual) {
        mutableStateOf(estaAutorizadoLosa)
    }

    LaunchedEffect(clavePaseActual, estaAutorizadoLosa) {
        if (estaAutorizadoLosa && !yaAutorizadoAntes) {
            yaAutorizadoAntes = true
            vibrarConfirmacion(context, 350L)
            val pesoTxt = String.format(Locale.US, "%.1f", paseActual?.pesoKg ?: 0.0)
            Toast.makeText(
                context,
                "¡Embarque autorizado en losa! ($pesoTxt kg)",
                Toast.LENGTH_LONG
            ).show()
        } else if (!estaAutorizadoLosa) {
            yaAutorizadoAntes = false
        }
    }

    if (mostrarDialogoLogout) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoLogout = false },
            title = { Text("Cerrar sesión", fontWeight = FontWeight.Bold) },
            text = {
                Text("¿Seguro que deseas salir de tu cuenta? Podrás volver a consultar tu pase QR cuando inicies sesión nuevamente.")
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

    invitadoAEliminar?.let { objetivo ->
        AlertDialog(
            onDismissRequest = { invitadoAEliminar = null },
            title = { Text("Eliminar registro", fontWeight = FontWeight.Bold) },
            text = {
                Text("¿Seguro que deseas eliminar la inscripción de ${objetivo.nombreCompleto} (${objetivo.rut})? También se borrará en el panel del Operador.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarInvitado(objetivo) { ok, msg ->
                            if (ok) {
                                val eraActivo = (idPaseActivo != null && idPaseActivo == objetivo.id) ||
                                    (idPaseActivo == null && rutPaseActivo.equals(objetivo.rut, ignoreCase = true))
                                if (eraActivo) {
                                    ultimoInscrito = null
                                    idPaseActivo = null
                                    rutPaseActivo = null
                                }
                            }
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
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

    Scaffold(
        topBar = {
            CapebeTopBar(
                titulo = when (tabSeleccionada) {
                    0 -> "Vuelos Recreativos"
                    1 -> "Inscripción en Vuelo"
                    else -> "Mi Pase de Embarque"
                },
                subtitulo = when (tabSeleccionada) {
                    0 -> "Base Tobalaba · Sync $horaUltimaSync"
                    1 -> "Vuelos activos: ${listaVuelos.size} · Sync $horaUltimaSync"
                    else -> "Estado en vivo · Sync $horaUltimaSync"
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
                    onClick = {
                        tabSeleccionada = 1
                        if (pasoInscripcion == 3) pasoInscripcion = 1
                        viewModel.cargarInvitados()
                    },
                    icon = { Icon(Icons.Default.Edit, contentDescription = "Inscribirme") },
                    label = { Text("Inscribirme") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
                NavigationBarItem(
                    selected = tabSeleccionada == 2,
                    onClick = {
                        tabSeleccionada = 2
                        viewModel.cargarInvitados()
                        horaUltimaSync = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                    },
                    icon = { Icon(Icons.Default.AccountBox, contentDescription = "Mi Pase") },
                    label = { Text("Mi Pase") },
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
            // ==================== TAB 0: INICIO ====================
            0 -> {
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
                                    .padding(20.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    StatusBadge(
                                        texto = if (listaVuelos.isNotEmpty()) {
                                            "${listaVuelos.size} vuelo(s) activo(s)"
                                        } else {
                                            "Sin vuelos programados"
                                        },
                                        tipo = if (listaVuelos.isNotEmpty()) BadgeTipo.EXITO else BadgeTipo.PENDIENTE
                                    )
                                    Text(
                                        text = "Hola, $nombreMostrado",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Place,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.85f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Aeródromo Eulogio Sánchez · Tobalaba",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Button(
                                        onClick = {
                                            pasoInscripcion = 1
                                            tabSeleccionada = 1
                                            viewModel.cargarInvitados()
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.tertiary,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                    ) {
                                        Text("Inscribirme en un vuelo", fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        OutlinedButton(
                            onClick = { sincronizarManual() },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Sincronizar vuelos nuevos ($horaUltimaSync)",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (paseActual != null) {
                        item {
                            val bordeVivo by animateColorAsState(
                                targetValue = if (estaAutorizadoLosa) VerdeValidado else AmbarPendiente,
                                animationSpec = tween(350),
                                label = "bordeVivoInicio"
                            )
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { tabSeleccionada = 2 },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.2.dp, bordeVivo)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Tu pase · ${formatearCategoriaOficial(paseActual.categoria)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = if (estaAutorizadoLosa) {
                                                "Embarque autorizado · ${String.format(Locale.US, "%.1f", paseActual.pesoKg)} kg"
                                            } else {
                                                "Esperando control en losa"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = bordeVivo
                                        )
                                    }
                                    StatusBadge(
                                        texto = if (estaAutorizadoLosa) "Autorizado" else "En espera",
                                        tipo = if (estaAutorizadoLosa) BadgeTipo.EXITO else BadgeTipo.PENDIENTE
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
                            OutlinedButton(
                                onClick = {
                                    pasoInscripcion = 1
                                    tabSeleccionada = 1
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Inscripción", fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = { tabSeleccionada = 2 },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                            ) {
                                Icon(Icons.Default.AccountBox, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Mi Pase QR", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    item {
                        TarjetaVibracion()
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }

            // ==================== TAB 1: INSCRIPCIÓN PASO 1-2-3 ====================
            1 -> {
                val alertaDuplicado = remember(viewModel.rut, viewModel.nombreCompleto, listaInvitados) {
                    viewModel.verificarDuplicado()
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        StepProgressBar(
                            pasoActual = pasoInscripcion,
                            pasos = listOf("Datos", "Firma", "Confirmado")
                        )
                    }

                    when (pasoInscripcion) {
                        1 -> {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = "Datos del Pasajero",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        OutlinedTextField(
                                            value = viewModel.nombreCompleto,
                                            onValueChange = { viewModel.onNombreChange(it) },
                                            label = { Text("Nombre completo") },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Default.Person,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        OutlinedTextField(
                                            value = viewModel.rut,
                                            onValueChange = { viewModel.onRutChange(it) },
                                            label = { Text("RUT sintético (Ej: 12345678-5)") },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Default.AccountBox,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            },
                                            isError = viewModel.rutError != null,
                                            supportingText = {
                                                Text(
                                                    text = viewModel.rutError
                                                        ?: "Solo números y guión verificador válido (Módulo 11)"
                                                )
                                            },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        if (alertaDuplicado != null) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.errorContainer,
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = alertaDuplicado,
                                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(10.dp)
                                                )
                                            }
                                        }

                                        Text(
                                            text = "Categoría",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            FilterChip(
                                                selected = viewModel.categoria == "SOCIO_CLUB",
                                                onClick = { viewModel.onCategoriaChange("SOCIO_CLUB") },
                                                label = { Text("Socio CAPEBE", fontWeight = FontWeight.SemiBold) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                    selectedLabelColor = Color.White
                                                ),
                                                modifier = Modifier.weight(1f)
                                            )
                                            FilterChip(
                                                selected = viewModel.categoria == "BIENESTAR",
                                                onClick = { viewModel.onCategoriaChange("BIENESTAR") },
                                                label = { Text("Bienestar Banco", fontWeight = FontWeight.SemiBold) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                    selectedLabelColor = Color.White
                                                ),
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }

                            // Solo vuelos reales creados por el Operador (sin horas preescritas)
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Vuelos disponibles (${listaVuelos.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    TextButton(onClick = { sincronizarManual() }) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Sincronizar")
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (listaVuelos.isNotEmpty()) {
                                        listaVuelos.forEach { vuelo ->
                                            val claveVuelo = claveUnicaVuelo(vuelo)
                                            val seleccionado = claveVueloSeleccionado == claveVuelo
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        claveVueloSeleccionado = claveVuelo
                                                        viewModel.onBloqueChange(vuelo.bloqueHorario)
                                                    },
                                                shape = RoundedCornerShape(14.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (seleccionado) {
                                                        MaterialTheme.colorScheme.primaryContainer
                                                    } else {
                                                        MaterialTheme.colorScheme.surface
                                                    }
                                                ),
                                                border = BorderStroke(
                                                    width = if (seleccionado) 1.6.dp else 1.dp,
                                                    color = if (seleccionado) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        MaterialTheme.colorScheme.outline
                                                    }
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        RadioButton(
                                                            selected = seleccionado,
                                                            onClick = {
                                                                claveVueloSeleccionado = claveVuelo
                                                                viewModel.onBloqueChange(vuelo.bloqueHorario)
                                                            }
                                                        )
                                                        Column {
                                                            Text(
                                                                text = "${vuelo.bloqueHorario} · ${vuelo.aeronaveMatricula}",
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                            Text(
                                                                text = "${vuelo.aeronaveModelo} · ${vuelo.pilotoAlMando}",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                            Text(
                                                                text = "Fecha: ${vuelo.fechaJornada} · ${vuelo.horasConsumidas} hrs",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                    }
                                                    StatusBadge(texto = "Programado", tipo = BadgeTipo.EXITO)
                                                }
                                            }
                                        }
                                    } else {
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(18.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = "Aún no hay vuelos programados por el Operador",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    textAlign = TextAlign.Center
                                                )
                                                Text(
                                                    text = "Cuando el Operador registre un vuelo en su panel, aparecerá aquí automáticamente.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    textAlign = TextAlign.Center
                                                )
                                                OutlinedButton(onClick = { sincronizarManual() }) {
                                                    Icon(Icons.Default.Refresh, contentDescription = null)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Buscar vuelos ahora")
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                Button(
                                    onClick = {
                                        val dup = viewModel.verificarDuplicado()
                                        if (viewModel.nombreCompleto.isBlank()) {
                                            Toast.makeText(
                                                context,
                                                "Ingresa el nombre completo",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } else if (!viewModel.esRutValido()) {
                                            Toast.makeText(
                                                context,
                                                viewModel.rutError ?: "RUT inválido",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } else if (dup != null) {
                                            Toast.makeText(context, dup, Toast.LENGTH_LONG).show()
                                        } else if (viewModel.bloqueHorario.isBlank()) {
                                            Toast.makeText(
                                                context,
                                                "Espera a que el Operador programe un vuelo disponible",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } else {
                                            pasoInscripcion = 2
                                        }
                                    },
                                    enabled = alertaDuplicado == null &&
                                        listaVuelos.isNotEmpty() &&
                                        viewModel.bloqueHorario.isNotBlank(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                ) {
                                    Text("Continuar a Firma", fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }

                        2 -> {
                            item {
                                FirmaCanvasCard(
                                    onFirmaRegistrada = { trazo ->
                                        viewModel.onFirmaChange(trazo)
                                    }
                                )
                            }

                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Checkbox(
                                        checked = aceptaTerminos,
                                        onCheckedChange = { aceptaTerminos = it },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                    Text(
                                        text = "Confirmo que leí y acepto el consentimiento de vuelo.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }

                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { pasoInscripcion = 1 },
                                        enabled = !viewModel.estaGuardando,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(0.4f)
                                            .height(50.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Atrás")
                                    }

                                    Button(
                                        onClick = {
                                            if (!aceptaTerminos) {
                                                Toast.makeText(
                                                    context,
                                                    "Debes aceptar el consentimiento",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                return@Button
                                            }
                                            viewModel.registrarInscripcionYFirma(
                                                onError = { errorMsg ->
                                                    Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                                                },
                                                onConfirmado = { guardado ->
                                                    ultimoInscrito = guardado
                                                    idPaseActivo = guardado.id
                                                    rutPaseActivo = guardado.rut
                                                    vibrarConfirmacion(context, 500L)
                                                    Toast.makeText(
                                                        context,
                                                        "Inscripción y pase QR generados",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                    pasoInscripcion = 3
                                                }
                                            )
                                        },
                                        enabled = !viewModel.estaGuardando,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.tertiary,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .weight(0.6f)
                                            .height(50.dp)
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (viewModel.estaGuardando) "Guardando..." else "Guardar Firma",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }

                        // ==================== PASO 3: CONFIRMACIÓN CON CATEGORÍA ====================
                        else -> {
                            item {
                                val confirmado = ultimoInscrito ?: paseActual
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .clip(CircleShape)
                                                .background(VerdeValidado),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(40.dp)
                                            )
                                        }

                                        Text(
                                            text = "¡Inscripción exitosa!",
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Tu pase QR con los datos del vuelo y categoría ya está disponible.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )

                                        if (confirmado != null) {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(14.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    DetalleFilaPase("Pasajero", confirmado.nombreCompleto)
                                                    DetalleFilaPase("RUT", confirmado.rut)
                                                    DetalleFilaPase("Categoría", formatearCategoriaOficial(confirmado.categoria))
                                                    DetalleFilaPase("Bloque horario", confirmado.bloqueHorario)
                                                }
                                            }
                                        }

                                        Button(
                                            onClick = { tabSeleccionada = 2 },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = Color.White
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                        ) {
                                            Text("Ver Mi Pase QR", fontWeight = FontWeight.Bold)
                                        }

                                        OutlinedButton(
                                            onClick = { pasoInscripcion = 1 },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Nueva inscripción")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ==================== TAB 2: MI PASE QR VIVO EN TIEMPO REAL ====================
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        if (paseActual != null) {
                            val categoriaLegible = formatearCategoriaOficial(paseActual.categoria)
                            val infoVuelo = remember(paseActual, listaVuelos) {
                                generarInfoVueloParaPase(paseActual, listaVuelos)
                            }
                            val payloadQr = remember(paseActual, infoVuelo, categoriaLegible) {
                                buildString {
                                    appendLine("CAPEBE - PASE DE EMBARQUE")
                                    appendLine("Codigo: ${infoVuelo.codigoPase}")
                                    appendLine("Pasajero: ${paseActual.nombreCompleto}")
                                    appendLine("RUT: ${paseActual.rut}")
                                    appendLine("Categoria: $categoriaLegible")
                                    appendLine("Bloque: ${infoVuelo.bloque}")
                                    appendLine("Aeronave: ${infoVuelo.aeronave} (${infoVuelo.matricula})")
                                    appendLine("Piloto: ${infoVuelo.piloto}")
                                    appendLine("Base: ${infoVuelo.base}")
                                    append("Consentimiento: ${if (paseActual.consentimientoFirmado) "FIRMADO" else "PENDIENTE"}")
                                }
                            }

                            val colorEstadoBanner by animateColorAsState(
                                targetValue = when {
                                    estaAutorizadoLosa -> VerdeValidado
                                    paseActual.consentimientoFirmado -> AmbarPendiente
                                    else -> MaterialTheme.colorScheme.error
                                },
                                animationSpec = tween(durationMillis = 400),
                                label = "colorEstadoPase"
                            )
                            val fondoEstadoBanner by animateColorAsState(
                                targetValue = when {
                                    estaAutorizadoLosa -> VerdeFondoSuave
                                    paseActual.consentimientoFirmado -> AmbarPendiente.copy(alpha = 0.14f)
                                    else -> MaterialTheme.colorScheme.errorContainer
                                },
                                animationSpec = tween(durationMillis = 400),
                                label = "fondoEstadoPase"
                            )

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(
                                    width = if (estaAutorizadoLosa) 1.8.dp else 1.dp,
                                    color = if (estaAutorizadoLosa) VerdeValidado else MaterialTheme.colorScheme.outline
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "PASE DE EMBARQUE",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.primary,
                                            letterSpacing = 1.sp
                                        )
                                        StatusBadge(texto = infoVuelo.codigoPase, tipo = BadgeTipo.INFO)
                                    }

                                    QrCodeCanvas(codigo = payloadQr)

                                    Text(
                                        text = paseActual.nombreCompleto,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "RUT: ${paseActual.rut}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    StatusBadge(
                                        texto = categoriaLegible,
                                        tipo = if (paseActual.categoria == "BIENESTAR") BadgeTipo.INFO else BadgeTipo.EXITO
                                    )

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        DetalleFilaPase("Categoría", categoriaLegible)
                                        DetalleFilaPase("Aeronave", "${infoVuelo.aeronave} (${infoVuelo.matricula})")
                                        DetalleFilaPase("Piloto asignado", infoVuelo.piloto)
                                        DetalleFilaPase("Bloque horario", infoVuelo.bloque)
                                        DetalleFilaPase("Base", infoVuelo.base)
                                        DetalleFilaPase(
                                            "Peso verificado",
                                            if (paseActual.pesoKg > 0.0) {
                                                "${String.format(Locale.US, "%.1f", paseActual.pesoKg)} kg"
                                            } else {
                                                "Pendiente de báscula en losa"
                                            }
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = fondoEstadoBanner,
                                        border = BorderStroke(1.dp, colorEstadoBanner.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (estaAutorizadoLosa) {
                                                    Icons.Default.CheckCircle
                                                } else {
                                                    Icons.Default.Info
                                                },
                                                contentDescription = null,
                                                tint = colorEstadoBanner,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = when {
                                                    estaAutorizadoLosa ->
                                                        "EMBARQUE AUTORIZADO · ${String.format(Locale.US, "%.1f", paseActual.pesoKg)} kg"
                                                    paseActual.consentimientoFirmado ->
                                                        "Firmado · Esperando control en losa"
                                                    else ->
                                                        "Pendiente de firma DGAC"
                                                },
                                                color = colorEstadoBanner,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.labelMedium,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = { sincronizarManual() },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Sincronizar vuelos y estado ahora", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        } else {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Aún no tienes un pase generado",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Button(
                                        onClick = {
                                            pasoInscripcion = 1
                                            tabSeleccionada = 1
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.tertiary,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Ir a Inscripción", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    if (listaInvitados.isNotEmpty()) {
                        item {
                            Text(
                                text = "Pases registrados (${listaInvitados.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        items(listaInvitados) { inv ->
                            val invAutorizado = inv.consentimientoFirmado && inv.pesoKg > 0.0
                            val esSeleccionado = if (paseActual?.id != null && inv.id != null) {
                                paseActual.id == inv.id
                            } else {
                                paseActual?.rut.equals(inv.rut, ignoreCase = true)
                            }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        ultimoInscrito = inv
                                        idPaseActivo = inv.id
                                        rutPaseActivo = inv.rut
                                    },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(
                                    width = if (esSeleccionado) 1.5.dp else 1.dp,
                                    color = if (esSeleccionado) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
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
                                                text = formatearCategoriaOficial(inv.categoria),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        StatusBadge(
                                            texto = when {
                                                invAutorizado -> "Autorizado"
                                                inv.consentimientoFirmado -> "En espera"
                                                else -> "Pendiente"
                                            },
                                            tipo = when {
                                                invAutorizado -> BadgeTipo.EXITO
                                                inv.consentimientoFirmado -> BadgeTipo.INFO
                                                else -> BadgeTipo.PENDIENTE
                                            }
                                        )
                                        IconButton(onClick = { invitadoAEliminar = inv }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Eliminar registro",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }
        }
    }
}

@Composable
private fun DetalleFilaPase(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}