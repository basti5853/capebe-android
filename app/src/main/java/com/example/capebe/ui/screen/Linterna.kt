package com.example.capebe.ui.screen

import android.content.Context
import android.hardware.camera2.CameraManager
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun TarjetaLinterna() {
    val context = LocalContext.current
    val cameraManager = remember {
        context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    }
    var linternaActiva by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Baliza / Linterna de Pista",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (linternaActiva) "Estado: ENCENDIDA" else "Estado: APAGADA",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Button(
                onClick = {
                    try {
                        val cameraId = cameraManager.cameraIdList.firstOrNull()
                        if (cameraId != null) {
                            val nuevoEstado = !linternaActiva
                            cameraManager.setTorchMode(cameraId, nuevoEstado)
                            linternaActiva = nuevoEstado
                            Log.d("LinternaCAPEBE", "Linterna cambiada a: $nuevoEstado")
                        }
                    } catch (e: Exception) {
                        Log.e("LinternaCAPEBE", "Error al controlar linterna en emulador/dispositivo", e)
                    }
                }
            ) {
                Text(if (linternaActiva) "Apagar" else "Encender")
            }
        }
    }
}