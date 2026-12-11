# Campo Fresco (Android / Java)

![Java 11](https://img.shields.io/badge/Java-11-256D34?style=flat-square)
![Android SDK 37](https://img.shields.io/badge/Android-minSdk%2026%20%7C%20targetSdk%2037-184E24?style=flat-square)
![SQLite](https://img.shields.io/badge/Base%20de%20Datos-SQLite-256D34?style=flat-square)
![OpenStreetMap](https://img.shields.io/badge/Mapa-OpenStreetMap%20%2B%20GPS-D95D00?style=flat-square)

Aplicación móvil nativa desarrollada en **Java y Android Studio** para la verdulería **Campo Fresco**, correspondiente al Examen Final de **Taller de Nuevas Tecnologías** en el Instituto Profesional Virginio Gómez (Semestre 2026-2).

**Página web del proyecto (GitHub Pages):** https://franciscofigueroa1.github.io/campofresco/

## Funcionalidades principales
1. **Visualización de ofertas y productos:** catálogo con 10 productos agrícolas, fotografías de alta calidad, tabla comparativa de ofertas destacadas (`TableLayout`), buscador en vivo y filtro por categoría (`Spinner`).
2. **Realización de pedidos e historial:** gestión de carrito compartido con validación real de stock, selector de horario de retiro, guardado transaccional en SQLite y seguimiento en vivo del estado del pedido (`Recibido`, `En preparación`, `Listo para retiro`).
3. **Integración GPS y mapa interactivo:** solicitud de permisos de ubicación en tiempo de ejecución, lectura de coordenadas con `FusedLocationProviderClient` (con respaldo nativo `LocationManager`), mapa interactivo OpenStreetMap (`osmdroid`) con marcador del local, punto de retiro seleccionable y cálculo de distancia Haversine.

## Datos académicos
- **Asignatura:** Taller de Nuevas Tecnologías (PA26-04724)
- **Docente:** Pablo Calderón Cornejo
- **Alumno:** Francisco Figueroa (`francisco.figueroa1@virginiogomez.cl`)
- **Fecha:** 11/12/2026

## Documentación
- [Análisis de Requisitos y Objetivos](docs/ANALISIS_REQUISITOS.md)
- [Sitio web del proyecto (GitHub Pages)](https://franciscofigueroa1.github.io/campofresco/)

## Cobertura de la rúbrica de evaluación (80 puntos)

| Criterio (10 pts) | Implementación en el repositorio |
|---|---|
| 1. Creación de Activitys | `LoginActivity`, `MainActivity`, `DetalleProductoActivity`, `PedidoActivity`, `MapaRetiroActivity`, `HistorialPedidosActivity` con paso de datos por `Intent` y `ActivityResultLauncher` |
| 2. Creación de procesos | `PedidoExecutor` (`ExecutorService` + `Handler`) y `PedidoProcesoService` (`ScheduledExecutorService` con actualizaciones por broadcast interno no exportado) |
| 3. Trabajo con sensores | `AcelerometroHelper` (`SensorManager`, cálculo de fuerza G en vivo, detección de agitación con cooldown y degradación segura sin sensor) |
| 4. GPS y Mapas | `MapaRetiroActivity` (permisos `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`, `FusedLocationProviderClient`, respaldo `LocationManager`, mapa `osmdroid` y `UbicacionUtils`) |
| 5. Elementos de seguridad | `SeguridadUtils` (PBKDF2-HMAC-SHA256 + salt aleatorio de 16 bytes, comparación en tiempo constante), `SessionManager` (bloqueo temporal tras 5 intentos fallidos), consultas SQL parametrizadas, actividades internas no exportadas y `data_extraction_rules.xml` |
| 6. Elementos de UI | `ConstraintLayout`, `LinearLayout`, `TableLayout`, `ScrollView`, `RecyclerView`, `CardView`, `Spinner`, `TextView`, `EditText`, `Button`, iconos vectoriales nativos y módulos UI reutilizables (`modulo_barra_superior`, `modulo_resumen_carrito`) |
| 7. Base de datos | `CampoFrescoDbHelper` (SQLite con 4 tablas y llaves foráneas), `UsuarioDao`, `ProductoDao` y `PedidoDao` con transacciones atómicas |
| 8. Proyecto y Git | App completa Campo Fresco, análisis de requisitos, 4 suites de pruebas unitarias e historial progresivo de commits |

## Estructura del proyecto
```text
app/src/main/java/cl/francisco/campofresco/
|-- MainActivity.java
|-- data/
|   |-- CampoFrescoDbHelper.java
|   |-- CarritoManager.java
|   |-- PedidoDao.java
|   |-- ProductoDao.java
|   `-- UsuarioDao.java
|-- model/
|   |-- ItemPedido.java
|   |-- Pedido.java
|   |-- Producto.java
|   `-- Usuario.java
|-- security/
|   |-- SeguridadUtils.java
|   `-- SessionManager.java
|-- sensor/
|   `-- AcelerometroHelper.java
|-- service/
|   |-- PedidoExecutor.java
|   `-- PedidoProcesoService.java
|-- ui/
|   |-- CarritoAdapter.java
|   |-- DetalleProductoActivity.java
|   |-- FormatoUtils.java
|   |-- HistorialAdapter.java
|   |-- HistorialPedidosActivity.java
|   |-- LoginActivity.java
|   |-- MapaRetiroActivity.java
|   |-- PedidoActivity.java
|   |-- ProductoAdapter.java
|   `-- UiInsetsHelper.java
`-- util/
    `-- UbicacionUtils.java
```

## Cuenta demo precargada
En la primera ejecución, SQLite crea automáticamente una cuenta de prueba con contraseña cifrada:
- **Correo:** `cliente@campofresco.cl`
- **Contraseña:** `Campo2026`

También se puede crear cualquier cuenta nueva desde la pantalla de acceso.

## Compilación y pruebas locales
El proyecto no requiere llaves privadas ni configuraciones externas para compilar y ejecutarse.

1. Clonar el repositorio y abrir la carpeta raíz en **Android Studio** (JDK 11+).
2. Ejecutar pruebas unitarias y compilar el APK de depuración:
   ```bash
   ./gradlew testDebugUnitTest assembleDebug
   ```
3. Verificar análisis estático:
   ```bash
   ./gradlew lintDebug
   ```
