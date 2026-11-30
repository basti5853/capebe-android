package com.example.capebe

import com.example.capebe.model.InvitadoModel
import com.example.capebe.repository.CapebeRepository
import com.example.capebe.ui.viewmodel.InvitadoViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class InvitadoViewModelTest : StringSpec({

    val testDispatcher = StandardTestDispatcher()

    beforeTest {
        Dispatchers.setMain(testDispatcher)
    }

    afterTest {
        Dispatchers.resetMain()
    }

    "esRutValido debe aceptar RUT sinteticos validos segun Modulo 11 y rechazar digitos falsos" {
        runTest(testDispatcher) {
            val repositoryMock = mockk<CapebeRepository>()
            coEvery { repositoryMock.obtenerInvitados() } returns emptyList()
            coEvery { repositoryMock.obtenerVuelos() } returns emptyList()

            val viewModel = InvitadoViewModel(repositoryMock)
            advanceUntilIdle()

            viewModel.onRutChange("12345678-5")
            viewModel.esRutValido() shouldBe true
            viewModel.rutError shouldBe null

            viewModel.onRutChange("11111111-1")
            viewModel.esRutValido() shouldBe true

            viewModel.onRutChange("12345678-9")
            viewModel.esRutValido() shouldBe false
        }
    }

    "verificarDuplicado debe bloquear RUT o nombre ya registrado" {
        runTest(testDispatcher) {
            val repositoryMock = mockk<CapebeRepository>()
            coEvery { repositoryMock.obtenerInvitados() } returns listOf(
                InvitadoModel(
                    id = 1L,
                    rut = "12345678-5",
                    nombreCompleto = "Sofía Paredes",
                    categoria = "BIENESTAR",
                    bloqueHorario = "10:00 - 10:45",
                    consentimientoFirmado = true
                )
            )
            coEvery { repositoryMock.obtenerVuelos() } returns emptyList()

            val viewModel = InvitadoViewModel(repositoryMock)
            advanceUntilIdle()

            viewModel.verificarDuplicado("12345678-5", "Otro Nombre") shouldNotBe null
            viewModel.verificarDuplicado("11111111-1", "sofía paredes") shouldNotBe null
            viewModel.verificarDuplicado("11111111-1", "Nombre Nuevo") shouldBe null
        }
    }

    "registrarInscripcionYFirma debe guardar el pasajero firmado y limpiar el formulario" {
        runTest(testDispatcher) {
            val repositoryMock = mockk<CapebeRepository>()
            val guardado = InvitadoModel(
                id = 20L,
                rut = "12345678-5",
                nombreCompleto = "Sofía Paredes",
                categoria = "BIENESTAR",
                pesoKg = 0.0,
                bloqueHorario = "10:00 - 10:45",
                consentimientoFirmado = true,
                firmaTrazo = "TRAZO_FIRMA_OK"
            )

            coEvery { repositoryMock.obtenerInvitados() } returns emptyList()
            coEvery { repositoryMock.obtenerVuelos() } returns emptyList()
            coEvery { repositoryMock.guardarInvitado(any()) } returns guardado

            val viewModel = InvitadoViewModel(repositoryMock)
            advanceUntilIdle()

            viewModel.onNombreChange("Sofía Paredes")
            viewModel.onRutChange("12345678-5")
            viewModel.onCategoriaChange("BIENESTAR")
            viewModel.onBloqueChange("10:00 - 10:45")
            viewModel.onFirmaChange("TRAZO_FIRMA_OK")

            var pasajeroConfirmado: InvitadoModel? = null
            viewModel.registrarInscripcionYFirma { pasajeroConfirmado = it }
            advanceUntilIdle()

            pasajeroConfirmado shouldBe guardado
            viewModel.invitados.value.size shouldBe 1
            viewModel.rut shouldBe ""
            viewModel.nombreCompleto shouldBe ""
            coVerify(exactly = 1) { repositoryMock.guardarInvitado(any()) }
        }
    }
})