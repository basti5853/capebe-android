package com.example.capebe

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.capebe.model.EstadisticaModel
import com.example.capebe.model.InvitadoModel
import com.example.capebe.model.VueloModel
import com.example.capebe.repository.CapebeRepository
import com.example.capebe.ui.components.ControlEmbarquePanel
import com.example.capebe.ui.screen.OperadorHomeScreen
import com.example.capebe.ui.theme.CAPEBETheme
import com.example.capebe.ui.viewmodel.OperadorViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private class FakeCapebeRepository : CapebeRepository() {
    override suspend fun obtenerInvitados(): List<InvitadoModel> = listOf(
        InvitadoModel(
            id = 1L,
            rut = "12345678-5",
            nombreCompleto = "Camila Herrera",
            categoria = "BIENESTAR",
            pesoKg = 64.5,
            bloqueHorario = "09:00 - 09:45",
            consentimientoFirmado = true
        )
    )

    override suspend fun obtenerVuelos(): List<VueloModel> = listOf(
        VueloModel(
            id = 1L,
            fechaJornada = "2026-11-30",
            bloqueHorario = "09:00 - 09:45",
            aeronaveMatricula = "CC-AEB",
            aeronaveModelo = "Cessna 172 Skyhawk",
            pilotoAlMando = "Cap. Carlos Méndez",
            numeroTripulantes = 3,
            horometroInicial = 1240.0,
            horometroFinal = 1240.75,
            horasConsumidas = 0.75
        )
    )

    override suspend fun obtenerEstadisticas(): EstadisticaModel = EstadisticaModel(
        totalInvitados = 1,
        totalConsentimientosFirmados = 1,
        totalVuelosRealizados = 1,
        totalHorasConsumidas = 0.75,
        totalAeronavesOperativas = 1
    )
}

@RunWith(AndroidJUnit4::class)
class CapebeScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun panelOperadorMuestraIndicadoresYControlEnTerreno() {
        val fakeViewModel = OperadorViewModel(FakeCapebeRepository())

        composeTestRule.setContent {
            CAPEBETheme(esOperador = true) {
                OperadorHomeScreen(
                    viewModel = fakeViewModel,
                    nombreUsuario = "Operador Prueba",
                    onLogout = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Panel de Jornada").assertIsDisplayed()
        composeTestRule.onNodeWithText("Iniciar control de pasajeros").assertIsDisplayed()

        composeTestRule.onNodeWithText("Terreno").performClick()
        composeTestRule.onNodeWithText("Escanear QR · Acceso Directo").assertIsDisplayed()
        composeTestRule.onNodeWithText("Camila Herrera").assertIsDisplayed()
    }

    @Test
    fun panelPesoDeshabilitaRegistroSiNoHayPesoValido() {
        val pasajeroPendiente = InvitadoModel(
            id = 2L,
            rut = "11111111-1",
            nombreCompleto = "Diego Fuentes",
            categoria = "SOCIO_CLUB",
            pesoKg = 0.0,
            bloqueHorario = "10:00 - 10:45",
            consentimientoFirmado = true
        )

        composeTestRule.setContent {
            CAPEBETheme(esOperador = true) {
                ControlEmbarquePanel(
                    invitado = pasajeroPendiente,
                    qrVerificado = false,
                    onAutorizarEmbarque = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Registro de Peso del Pasajero").assertIsDisplayed()
        composeTestRule.onNodeWithText("Registrar peso").assertIsNotEnabled()
    }
}