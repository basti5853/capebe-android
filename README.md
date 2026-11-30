# CAPEBE — Sistema de Gestión de Vuelos Recreativos y Control en Losa

Aplicación móvil Android desarrollada en **Kotlin + Jetpack Compose** bajo arquitectura **MVVM**, integrada con un microservicio **REST en Spring Boot (Java 21)** desplegado en **Render** y persistencia en **Supabase (PostgreSQL)**, complementada con base de datos local **Room (SQLite)** y pruebas automatizadas.

> Todos los registros y pruebas del sistema utilizan exclusivamente datos sintéticos o ficticios conforme a la normativa de protección de datos (Leyes N° 19.628 y N° 21.719).

## Estado del Proyecto

* **Arquitectura Android:** Estructura MVVM con `model/`, `data/local/` (Room + KSP), `data/api/` (Retrofit + OkHttp con timeout de 60s), `repository/`, `ui/components/`, `ui/navigation/`, `ui/screen/`, `ui/theme/` y `ui/viewmodel/`.
* **Roles y Autenticación Local:** Gestión de roles `INVITADO` y `OPERADOR` con registro, inicio y cierre de sesión mediante Room (`UsuarioEntity` y `UsuarioDao`) y navegación tipada con paletas diferenciadas.
* **Flujos Operativos y Recursos Nativos:**
  * **Invitado:** Inscripción por pasos, validación de RUT, firma táctil (`FirmaCanvasCard`), vibración (`Vibracion.kt`) y generación de código QR real con ZXing (`QrCodeCanvas`).
  * **Operador:** Refresco periódico, escáner QR con cámara (`zxing-android-embedded`), registro directo de peso del pasajero (`ControlEmbarquePanel`), programación de vuelos con cálculo automático de horómetro, reporte estadístico y utilidades de batería (`Bateria.kt`) y linterna (`Linterna.kt`).
* **Backend en la Nube:** Microservicio Spring Boot (`capebe-backend`) desplegado en Render (`https://capebe-backend.onrender.com/`) conectado a Supabase PostgreSQL.
* **Pruebas Automatizadas:**
  * Backend: Pruebas unitarias con **JUnit 5 + Mockito** (`InvitadoServiceTest` y `VueloServiceTest`).
  * Android: Pruebas unitarias con **Kotest + MockK** (`OperadorViewModelTest` e `InvitadoViewModelTest`) y pruebas de interfaz con **Compose Test** (`CapebeScreenTest`).
* **Empaquetado y Distribución:** APK `release` firmado (`app-release.apk`) generado y probado en dispositivo físico Redmi 9.

## Documentación de Arquitectura

Los diagramas de arquitectura del sistema se mantienen respaldados en la rama `documents` (`documents/diagrama-arquitectura-microservicios.png` y `documents/diagrama-arquitectura-proyecto.png`).
