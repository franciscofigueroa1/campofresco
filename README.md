# Campo Fresco (Android / Java)

Aplicación móvil en Java para la verdulería **Campo Fresco**, desarrollada para el Examen Final de **Taller de Nuevas Tecnologías** en el Instituto Profesional Virginio Gómez (Semestre 2026-2).

## Descripción
La aplicación permite a los clientes de la verdulería Campo Fresco:
1. Revisar las ofertas del día y el catálogo de productos agrícolas con imágenes y precios.
2. Armar y confirmar pedidos directamente desde el teléfono con respaldo en base de datos local.
3. Indicar el punto de retiro del pedido usando GPS y un mapa interactivo.

## Datos de la asignatura
- **Asignatura:** Taller de Nuevas Tecnologías (PA26-04724)
- **Docente:** Pablo Calderón Cornejo
- **Alumno:** Francisco Figueroa (`francisco.figueroa1@virginiogomez.cl`)
- **Fecha:** 11/12/2026

## Documentación
- [Análisis de Requisitos y Objetivos](docs/ANALISIS_REQUISITOS.md)

## Estructura técnica
| Módulo | Implementación |
|---|---|
| Plataforma | Java 11, Android SDK (`minSdk 26`, `targetSdk 37`), Gradle 9.5 |
| Activities | `LoginActivity`, `MainActivity`, `DetalleProductoActivity`, `PedidoActivity`, `MapaRetiroActivity`, `HistorialPedidosActivity` |
| Interfaz (UI) | `ConstraintLayout`, `LinearLayout`, `TableLayout`, `ScrollView`, `RecyclerView`, `CardView`, `Spinner`, `TextView`, `EditText`, `Button` y componentes reutilizables |
| Base de datos | SQLite (`SQLiteOpenHelper`) con tablas `usuarios`, `productos`, `pedidos` y `detalle_pedido` |
| Seguridad | Contraseñas cifradas con PBKDF2-HMAC-SHA256 y salt aleatorio, bloqueo temporal tras intentos fallidos, consultas SQL parametrizadas, validación de formularios y `.gitignore` sin secretos |
| Procesos | Hilos en segundo plano (`ExecutorService` + `Handler`) y `Service` local para procesar pedidos |
| Sensores | `SensorManager` con acelerómetro (agitar para refrescar ofertas y lectura en pantalla con control de ausencia de hardware) |
| GPS y Mapas | `FusedLocationProviderClient` con permisos en tiempo de ejecución y mapa interactivo con marcador del local y punto de retiro |

## Cuenta de prueba precargada
Al iniciar la app por primera vez, SQLite crea una cuenta de demostración con contraseña cifrada:
- **Correo:** `cliente@campofresco.cl`
- **Contraseña:** `Campo2026`

También se puede registrar cualquier cuenta nueva desde la pantalla de acceso.

## Compilación local
1. Abrir la carpeta del proyecto en **Android Studio**.
2. Sincronizar Gradle (JDK 11 o superior).
3. Compilar con:
   ```bash
   ./gradlew assembleDebug
   ```
