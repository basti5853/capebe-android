New-Item -ItemType Directory -Force -Path ".\documents" | Out-Null

@'
# CAPEBE — Sistema de Gestión de Vuelos Recreativos y Control en Losa

Aplicación móvil Android desarrollada en **Kotlin + Jetpack Compose** bajo arquitectura **MVVM**, integrada con un microservicio **REST en Spring Boot (Java 21)** desplegado en **Render** y persistencia en **Supabase (PostgreSQL)**, complementada con base de datos local **Room (SQLite)** y pruebas automatizadas.

> Todos los registros y pruebas del sistema utilizan exclusivamente datos sintéticos o ficticios conforme a la normativa de protección de datos (Leyes N° 19.628 y N° 21.719).

## Estado del Proyecto

* **Arquitectura Android:** Estructura MVVM con `model/`, `data/local/` (Room + KSP), `data/api/` (Retrofit + OkHttp con timeout de 60s), `repository/`, `ui/components/`, `ui/navigation/`, `ui/screen/`, `ui/theme/` y `ui/viewmodel/`.
* **Roles y Autenticación Local:** Gestión de roles `INVITADO` y `OPERADOR` con registro, inicio y cierre de sesión mediante Room (`UsuarioEntity` y `UsuarioDao`) y navegación tipada con paletas diferenciadas.
* **Flujos Operativos y Recursos Nativos:**
  * **Invitado:** Inscripción por pasos, validación de RUT, firma táctil (`FirmaCanvasCard`), vibración (`Vibracion.kt`) y generación de código QR real con ZXing (`QrCodeCanvas`).
  * **Operador:** Refresco periódico, escáner QR con cámara (`zxing-android-embedded`), registro de peso del pasajero (`ControlEmbarquePanel`), programación de vuelos con cálculo automático de horómetro, reporte estadístico y utilidades de batería (`Bateria.kt`) y linterna (`Linterna.kt`).
* **Backend en la Nube:** Microservicio Spring Boot (`capebe-backend`) desplegado en Render (`https://capebe-backend.onrender.com/`) conectado a Supabase PostgreSQL.
* **Pruebas Automatizadas:**
  * Backend: Pruebas unitarias con **JUnit 5 + Mockito** (`InvitadoServiceTest` y `VueloServiceTest`).
  * Android: Pruebas unitarias con **Kotest + MockK** (`OperadorViewModelTest` e `InvitadoViewModelTest`) y pruebas de interfaz con **Compose Test** (`CapebeScreenTest`).
* **Empaquetado y Distribución:** APK `release` firmado (`app-release.apk`) generado y validado en dispositivo físico Redmi 9.

## Documentación de Arquitectura

Los diagramas del sistema se encuentran en la carpeta `documents/` (sincronizados en `main`, `develop` y la rama `documents`):
* `documents/diagrama-arquitectura-microservicios.png`
* `documents/diagrama-arquitectura-proyecto.png`
'@ | Set-Content -Path ".\README.md" -Encoding UTF8

@'
flowchart LR
    subgraph Android["App Android CAPEBE (Kotlin + Compose)"]
        UI["Pantallas por Rol<br/>Invitado / Operador"]
        VM["ViewModels (MVVM)<br/>StateFlow + Corrutinas"]
        REPO["CapebeRepository"]
        ROOM[("Room / SQLite<br/>Usuarios y Caché Offline")]
        RETRO["Retrofit + OkHttp<br/>HTTPS (60s timeout)"]
    end

    subgraph Cloud["Backend en Render (Docker + Java 21)"]
        CTRL["Controllers REST<br/>/api/invitados<br/>/api/vuelos<br/>/api/vuelos/estadisticas"]
        SVC["Services<br/>Reglas DGAC, Horómetro,<br/>Anti-duplicados (409)"]
        JPA["Spring Data JPA<br/>Repositories"]
    end

    subgraph DB["Supabase Cloud"]
        PG[("PostgreSQL<br/>Tablas: invitados, vuelos")]
    end

    UI --> VM --> REPO
    REPO --> ROOM
    REPO --> RETRO
    RETRO -- "GET / POST / PUT / DELETE (JSON)" --> CTRL
    CTRL --> SVC --> JPA --> PG
'@ | Set-Content -Path ".\documents\diagrama-arquitectura-microservicios.mmd" -Encoding UTF8

@'
flowchart TD
    APP["MainActivity.kt<br/>CAPEBETheme"] --> NAV["AppNavigation.kt<br/>Rutas por Rol"]

    NAV --> AUTH["Autenticación Local<br/>LoginScreen / RegisterScreen<br/>LoginViewModel / RegisterViewModel"]
    NAV --> INV["Rol Invitado<br/>InvitadoHomeScreen<br/>InvitadoViewModel"]
    NAV --> OP["Rol Operador<br/>OperadorHomeScreen<br/>OperadorViewModel"]

    AUTH --> LOCAL["data/local/ (Room)<br/>AppDatabase · UsuarioDao"]
    INV --> NAT_INV["Recursos Nativos Invitado<br/>FirmaCanvasCard · Vibracion · Pase QR"]
    OP --> NAT_OP["Recursos Nativos Operador<br/>Cámara QR (ZXing) · Bateria · Linterna"]

    INV --> REPO["repository/CapebeRepository.kt"]
    OP --> REPO
    REPO --> API["data/api/RetrofitCapebe.kt<br/>CapebeApi.kt"]
    API --> RENDER["Render: capebe-backend.onrender.com"]

    TESTS["Testing Híbrido<br/>Kotest + MockK · Compose Test · JUnit 5"] -. "Valida" .-> REPO
'@ | Set-Content -Path ".\documents\diagrama-arquitectura-proyecto.mmd" -Encoding UTF8
