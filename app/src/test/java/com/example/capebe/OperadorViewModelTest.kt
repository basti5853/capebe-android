package com.example.capebe

import com.example.capebe.model.EstadisticaModel
import com.example.capebe.model.InvitadoModel
import com.example.capebe.model.VueloModel
import com.example.capebe.repository.CapebeRepository
import com.example.capebe.ui.viewmodel.OperadorViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coJustRun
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
class OperadorViewModelTest : StringSpec({

    val testDispatcher = StandardTestDispatcher()

    beforeTest {
        Dispatchers.setMain(testDispatcher)
    }

    afterTest {
        Dispatchers.resetMain()
    }

    "cargarDatosOperacion debe poblar invitados, vuelos y estadisticas desde el repositorio" {
        runTest(testDispatcher) {
            val repositoryMock = mockk<CapebeRepository>()

            val invitadosEsperados = listOf(
                InvitadoModel(
                    id = 1L,
                    rut = "12345678-5",
                    nombreCompleto = "María Soto",
                    categoria = "BIENESTAR",
                    pesoKg = 68.0,
                    bloqueHorario = "09:00 - 09:45",
                    consentimientoFirmado = true
                )
            )
            val vuelosEsperados = listOf(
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
            val estadisticasEsperadas = EstadisticaModel(
                totalInvitados = 1,
                totalConsentimientosFirmados = 1,
                totalVuelosRealizados = 1,
                totalHorasConsumidas = 0.75,
                totalAeronavesOperativas = 1
            )

            coEvery { repositoryMock.obtenerInvitados() } returns invitadosEsperados
            coEvery { repositoryMock.obtenerVuelos() } returns vuelosEsperados
            coEvery { repositoryMock.obtenerEstadisticas() } returns estadisticasEsperadas

            val viewModel = OperadorViewModel(repositoryMock)
            viewModel.cargarDatosOperacion()
            advanceUntilIdle()

            viewModel.invitados.value shouldContainExactly invitadosEsperados
            viewModel.vuelos.value shouldContainExactly vuelosEsperados
            viewModel.estadisticas.value shouldBe estadisticasEsperadas
        }
    }

    "actualizarPesoInvitado debe actualizar el peso en memoria y sincronizar con el repositorio" {
        runTest(testDispatcher) {
            val repositoryMock = mockk<CapebeRepository>()
            val pasajeroInicial = InvitadoModel(
                id = 5L,
                rut = "11111111-1",
                nombreCompleto = "Pedro Lagos",
                categoria = "SOCIO_CLUB",
                pesoKg = 0.0,
                bloqueHorario = "10:00 - 10:45",
                consentimientoFirmado = true
            )
            val pasajeroPesado = pasajeroInicial.copy(pesoKg = 76.5)

            coEvery { repositoryMock.obtenerInvitados() } returns listOf(pasajeroInicial)
            coEvery { repositoryMock.obtenerVuelos() } returns emptyList()
            coEvery { repositoryMock.obtenerEstadisticas() } returns EstadisticaModel(totalInvitados = 1)
            coEvery { repositoryMock.actualizarInvitado(5L, pasajeroPesado) } returns pasajeroPesado

            val viewModel = OperadorViewModel(repositoryMock)
            viewModel.cargarDatosOperacion()
            advanceUntilIdle()

            viewModel.actualizarPesoInvitado(pasajeroInicial, 76.5)
            advanceUntilIdle()

            viewModel.invitados.value.first().pesoKg shouldBe 76.5
            coVerify(exactly = 1) { repositoryMock.actualizarInvitado(5L, pasajeroPesado) }
        }
    }

    "registrarVueloYHorometro debe rechazar horometro final menor o igual al inicial" {
        runTest(testDispatcher) {
            val repositoryMock = mockk<CapebeRepository>(relaxed = true)
            val viewModel = OperadorViewModel(repositoryMock)

            viewModel.registrarVueloYHorometro(
                fecha = "2026-11-30",
                bloque = "10:00 - 10:45",
                matricula = "CC-AEC",
                modelo = "Cessna 152",
                piloto = "Cap. Roberto Silva",
                tripulantes = 2,
                hInicial = 1245.0,
                hFinal = 1244.0
            )
            advanceUntilIdle()

            viewModel.vuelos.value.size shouldBe 0
            coVerify(exactly = 0) { repositoryMock.guardarVuelo(any()) }
        }
    }

    "eliminarInvitado debe quitar al pasajero del listado y sincronizar con el repositorio" {
        runTest(testDispatcher) {
            val repositoryMock = mockk<CapebeRepository>()
            val pasajero = InvitadoModel(
                id = 8L,
                rut = "22222222-2",
                nombreCompleto = "Luis Paredes",
                categoria = "BIENESTAR",
                pesoKg = 70.0,
                bloqueHorario = "11:00 - 11:45",
                consentimientoFirmado = true
            )

            coEvery { repositoryMock.obtenerInvitados() } returns listOf(pasajero)
            coEvery { repositoryMock.obtenerVuelos() } returns emptyList()
            coEvery { repositoryMock.obtenerEstadisticas() } returns EstadisticaModel()
            coJustRun { repositoryMock.eliminarInvitado(8L) }

            val viewModel = OperadorViewModel(repositoryMock)
            viewModel.cargarDatosOperacion()
            advanceUntilIdle()

            viewModel.eliminarInvitado(pasajero)
            advanceUntilIdle()

            viewModel.invitados.value.size shouldBe 0
            coVerify(exactly = 1) { repositoryMock.eliminarInvitado(8L) }
        }
    }
})