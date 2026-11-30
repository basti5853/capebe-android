package com.example.capebe.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.capebe.model.InvitadoModel
import java.util.Locale

@Composable
fun ControlEmbarquePanel(
    invitado: InvitadoModel,
    qrVerificado: Boolean,
    onAutorizarEmbarque: (Double) -> Unit
) {
    var pesoInput by remember(invitado.rut, invitado.pesoKg) {
        mutableStateOf(
            if (invitado.pesoKg > 0.0) {
                String.format(Locale.US, "%.1f", invitado.pesoKg)
            } else {
                ""
            }
        )
    }

    val pesoNumerico = pesoInput.replace(",", ".").toDoubleOrNull()
    val pesoValido = pesoNumerico != null && pesoNumerico > 0.0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HorizontalDivider()

        Text(
            text = "Registro de Peso del Pasajero",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        if (qrVerificado) {
            Text(
                text = "QR leído · Ingresa el peso para registrar",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    val actual = pesoInput.replace(",", ".").toDoubleOrNull() ?: 70.0
                    val nuevo = (actual - 1.0).coerceAtLeast(1.0)
                    pesoInput = String.format(Locale.US, "%.1f", nuevo)
                }
            ) {
                Text("−")
            }
            OutlinedTextField(
                value = pesoInput,
                onValueChange = { pesoInput = it },
                label = { Text("Peso (kg)") },
                placeholder = { Text("Ej: 72.5") },
                singleLine = true,
                isError = pesoInput.isNotBlank() && !pesoValido,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = {
                    val actual = pesoInput.replace(",", ".").toDoubleOrNull() ?: 70.0
                    val nuevo = (actual + 1.0).coerceAtMost(250.0)
                    pesoInput = String.format(Locale.US, "%.1f", nuevo)
                }
            ) {
                Text("+")
            }
        }

        if (pesoInput.isNotBlank() && !pesoValido) {
            Text(
                text = "Ingresa un peso mayor a 0 kg",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = {
                pesoNumerico?.let { onAutorizarEmbarque(it) }
            },
            enabled = pesoValido,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Registrar peso",
                fontWeight = FontWeight.Bold
            )
        }
    }
}