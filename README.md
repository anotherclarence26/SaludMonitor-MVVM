# SaludMonitor - Aplicacion Android Modular (MVVM)

Aplicacion Android desarrollada en **Kotlin** y **Jetpack Compose (Material 3)** que integra lectura de sensores en tiempo real, persistencia local en SQLite mediante Room y consumo/envio de datos REST con Retrofit y Corrutinas.

## Integrantes del Equipo
- **Jhon Clarence Ramirez Ortiz**
- **Carlos Ariel Franco**

## Descripcion Funcional

La aplicacion utiliza un `Scaffold` con `NavigationBar` (Material 3) y `NavHost` preservando el estado entre sus 3 modulos principales:

1. **Monitoreo Fisico (Sensores):** Lectura continua de los ejes X, Y, Z del acelerometro usando `SensorManager`. Implementa `DisposableEffect` junto con `LifecycleEventObserver` para liberar el sensor automaticamente al cambiar de pestana o minimizar la app.
2. **Gestion Local de Pacientes (Room DB):** Registro y eliminacion de pacientes en SQLite mediante `@Entity`, `@Dao` reactivo con `Flow`, `@Database` y `StateFlow` recolectado en Compose con `collectAsState()`.
3. **Consultas y Reportes en Red (Retrofit + Coroutines):** Conexion a JSONPlaceholder con operaciones `@GET` y `@POST`, gestionando los estados de interfaz (`Cargando`, `Exito`, `Error`) mediante una `sealed interface`.

## Arquitectura MVVM y Flujo de Datos

```mermaid
flowchart TD
    S[SensorManager / Acelerometro] -->|DisposableEffect| V[View / Jetpack Compose]
    V -->|Eventos de usuario| VM[ViewModel]
    VM -->|StateFlow / UiState| V
    VM -->|Room DAO - Flow| L[(SQLite / Room DB)]
    VM -->|Retrofit - Suspend| R((API REST / JSONPlaceholder))
```

### Estructura de Paquetes
- `model/`: Modelos de transferencia de datos (`ReporteDto`).
- `data/local/`: Entidad, DAO y configuracion de Room (`PacienteEntity`, `PacienteDao`, `AppDatabase`).
- `data/remote/`: Interfaz de endpoints y cliente Retrofit (`ApiService`, `RetrofitClient`).
- `viewmodel/`: Logica de presentacion y manejo reactivo de estados (`PacienteViewModel`, `ReporteViewModel`).
- `view/`: Pantallas declarativas en Jetpack Compose (`SensoresScreen`, `PacientesScreen`, `ReportesScreen`).
- `navigation/`: Rutas y grafo de navegacion (`AppNavigation`).

## Evidencias Visuales

| Pestana 1: Sensores | Pestana 2: Pacientes (Room) | Pestana 3: Reportes (Retrofit) |
| :---: | :---: | :---: |
| ![Sensores](screenshots/sensores.png) | ![Pacientes](screenshots/pacientes.png) | ![Reportes](screenshots/reportes.png) |

## Requisitos de Compilacion
- Android Studio Ladybug o superior.
- JDK 17 / Kotlin 2.2+.
- Permiso `INTERNET` habilitado en `AndroidManifest.xml`.