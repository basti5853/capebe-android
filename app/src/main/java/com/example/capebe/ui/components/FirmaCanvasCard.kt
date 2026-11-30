package com.example.capebe.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.capebe.ui.theme.AzulMarinoCapebe
import com.example.capebe.ui.theme.BordeTarjeta

data class LineaTrazo(
    val inicio: Offset,
    val fin: Offset
)

@Composable
fun FirmaCanvasCard(
    onFirmaRegistrada: (String) -> Unit
) {
    val lineas = remember { mutableStateListOf<LineaTrazo>() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, BordeTarjeta),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Firma Táctil de Consentimiento",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = AzulMarinoCapebe
                )
                StatusBadge(
                    texto = if (lineas.isEmpty()) "Pendiente" else "Firmado",
                    tipo = if (lineas.isEmpty()) BadgeTipo.PENDIENTE else BadgeTipo.EXITO
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Dibuja tu firma con el dedo dentro del recuadro blanco:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(1.2.dp, BordeTarjeta, RoundedCornerShape(12.dp))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val linea = LineaTrazo(
                                inicio = change.position - dragAmount,
                                fin = change.position
                            )
                            lineas.add(linea)
                            onFirmaRegistrada("FIRMA_DIGITAL_TRAZOS_${lineas.size}")
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Línea guía inferior de firma
                    val yLinea = size.height - 28f
                    drawLine(
                        color = Color(0xFFDCE5F0),
                        start = Offset(24f, yLinea),
                        end = Offset(size.width - 24f, yLinea),
                        strokeWidth = 3f
                    )
                    lineas.forEach { linea ->
                        drawLine(
                            color = AzulMarinoCapebe,
                            start = linea.inicio,
                            end = linea.fin,
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (lineas.isEmpty()) "Sin trazos registrados" else "${lineas.size} trazos capturados",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = {
                        lineas.clear()
                        onFirmaRegistrada("")
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        tint = AzulMarinoCapebe
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Limpiar firma", color = AzulMarinoCapebe)
                }
            }
        }
    }
}