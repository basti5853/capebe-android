package com.example.capebe.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// INVITADO: Azul con detalles Naranjo
private val InvitadoLightScheme = lightColorScheme(
    primary = AzulMarinoCapebe,
    onPrimary = Color.White,
    primaryContainer = AzulCieloSuave,
    onPrimaryContainer = AzulMarinoCapebe,
    secondary = AzulMedioCapebe,
    onSecondary = Color.White,
    secondaryContainer = AzulCieloSuave,
    onSecondaryContainer = AzulTextoOscuro,
    tertiary = NaranjaOperativo,
    onTertiary = Color.White,
    tertiaryContainer = NaranjaSuave,
    onTertiaryContainer = NaranjaTextoOscuro,
    background = FondoAppClaro,
    onBackground = AzulTextoOscuro,
    surface = SuperficieBlanca,
    onSurface = AzulTextoOscuro,
    surfaceVariant = AzulCieloSuave,
    onSurfaceVariant = TextoSecundario,
    outline = BordeTarjeta
)

private val InvitadoDarkScheme = darkColorScheme(
    primary = AzulBrillanteDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF163257),
    onPrimaryContainer = Color(0xFFD6E8FF),
    secondary = AzulMedioCapebe,
    onSecondary = Color.White,
    tertiary = NaranjaOperativo,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF472508),
    onTertiaryContainer = NaranjaSuave,
    background = FondoOscuroAzul,
    onBackground = Color(0xFFEAF2FA),
    surface = SuperficieOscuraAzul,
    onSurface = Color(0xFFEAF2FA),
    surfaceVariant = Color(0xFF1C304D),
    onSurfaceVariant = Color(0xFFAABBD1),
    outline = Color(0xFF2A405E)
)

// OPERADOR: Naranjo con detalles Azul
private val OperadorLightScheme = lightColorScheme(
    primary = NaranjaOperadorOscuro,
    onPrimary = Color.White,
    primaryContainer = NaranjaSuave,
    onPrimaryContainer = NaranjaTextoOscuro,
    secondary = NaranjaOperativo,
    onSecondary = Color.White,
    secondaryContainer = NaranjaSuave,
    onSecondaryContainer = NaranjaTextoOscuro,
    tertiary = AzulMarinoCapebe,
    onTertiary = Color.White,
    tertiaryContainer = AzulCieloSuave,
    onTertiaryContainer = AzulMarinoCapebe,
    background = FondoOperadorClaro,
    onBackground = NaranjaTextoOscuro,
    surface = SuperficieBlanca,
    onSurface = NaranjaTextoOscuro,
    surfaceVariant = NaranjaSuave,
    onSurfaceVariant = Color(0xFF7A5A42),
    outline = BordeTarjetaOperador
)

private val OperadorDarkScheme = darkColorScheme(
    primary = NaranjaOperadorOscuro,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF472308),
    onPrimaryContainer = NaranjaSuave,
    secondary = NaranjaOperativo,
    onSecondary = Color.White,
    tertiary = AzulBrillanteDark,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF163257),
    onTertiaryContainer = Color(0xFFD6E8FF),
    background = FondoOscuroNaranjo,
    onBackground = Color(0xFFFAF0E6),
    surface = SuperficieOscuraNaranjo,
    onSurface = Color(0xFFFAF0E6),
    surfaceVariant = Color(0xFF382415),
    onSurfaceVariant = Color(0xFFD1B6A1),
    outline = Color(0xFF4F3420)
)

@Composable
fun CAPEBETheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    esOperador: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        esOperador && darkTheme -> OperadorDarkScheme
        esOperador && !darkTheme -> OperadorLightScheme
        !esOperador && darkTheme -> InvitadoDarkScheme
        else -> InvitadoLightScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}