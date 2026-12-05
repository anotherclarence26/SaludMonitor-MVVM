# 📱 SaludMonitor — Aplicación Android Modular (MVVM)

Aplicación Android desarrollada en **Kotlin** y **Jetpack Compose (Material 3)** que integra lectura de sensores en tiempo real, persistencia local en SQLite mediante Room y consumo/envío de datos REST con Retrofit y Corrutinas.

## 👥 Integrantes del Equipo
- **Jhon Clarence Ramírez Ortiz**
- **Carlos Ariel Franco**

## 🚀 Descripción Funcional

La aplicación utiliza un `Scaffold` con `NavigationBar` (Material 3) y `NavHost` preservando el estado entre sus 3 módulos principales:

1. **Monitoreo Físico (Sensores):** Lectura continua de los ejes X, Y, Z del acelerómetro usando `SensorManager`. Implementa `DisposableEffect` junto con `LifecycleEventObserver` para liberar el sensor automáticamente al cambiar de pestaña o minimizar la app.
2. **Gestión Local de Pacientes (Room DB):** Registro y eliminación de pacientes en SQLite mediante `@Entity`, `@Dao` reactivo con `Flow`, `@Database` y `StateFlow` recolectado en Compose con `collectAsState()`.
3. **Consultas y Reportes en Red (Retrofit + Coroutines):** Conexión a JSONPlaceholder con operaciones `@GET` y `@POST`, gestionando los estados de interfaz (`Cargando`, `Exito`, `Error`) mediante una `sealed interface`.

## 🏗️ Arquitectura MVVM y Flujo de Datos

```mermaid
flowchart LR
    V[View / Jetpack Compose] -->|Eventos de usuario| VM[ViewModel]
    VM -->|StateFlow / UiState| V
    VM -->|Room DAO - Flow| L[(SQLite / Room DB)]
    VM -->|Retrofit - Suspend| R((API REST / JSONPlaceholder))
    S[SensorManager / Acelerómetro] -->|DisposableEffect| V