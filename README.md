# Campo Fresco — Aplicación Móvil Android (Java)

Aplicación móvil desarrollada en **Android Studio (Java)** para la verdulería **"Campo Fresco"**, correspondiente al Examen Final de la asignatura **Taller de Nuevas Tecnologías** (Instituto Profesional Virginio Gómez, Semestre 2026-2).

## Propósito del proyecto
Mejorar la relación de la verdulería **Campo Fresco** con sus clientes ofreciendo una experiencia móvil clara y directa para:
1. **Visualizar ofertas y productos agrícolas** con imágenes de alta calidad y precios actualizados.
2. **Realizar pedidos** directamente desde la aplicación, con seguimiento de estado y respaldo en base de datos local.
3. **Indicar la ubicación exacta de retiro mediante GPS y mapa interactivo** para coordinar entregas eficientes.

## Datos académicos
- **Asignatura:** Taller de Nuevas Tecnologías (`PA26-04724`)
- **Docente:** Pablo Calderón Cornejo
- **Estudiante:** Francisco Figueroa (`francisco.figueroa1@virginiogomez.cl`)
- **Fecha:** 11/12/2026

## Documentación técnica
- [Análisis de Requisitos y Objetivos](docs/ANALISIS_REQUISITOS.md)

## Arquitectura y cobertura de requisitos
| Área | Tecnología / Implementación planificada |
|---|---|
| Lenguaje y plataforma | Java 11, Android SDK (`minSdk 26`, `targetSdk 37`), Gradle 9.5 |
| Activities y navegación | `LoginActivity`, `MainActivity`, `DetalleProductoActivity`, `PedidoActivity`, `MapaRetiroActivity`, `HistorialPedidosActivity` |
| Interfaz de usuario (UI) | `ConstraintLayout`, `LinearLayout`, `TableLayout`, `ScrollView`, `RecyclerView`, `CardView`, `Spinner`, `TextView`, `EditText`, `Button` y módulos UI reutilizables |
| Base de datos | SQLite (`SQLiteOpenHelper`) con tablas `usuarios`, `productos`, `pedidos` y `detalle_pedido` |
| Seguridad | Hash criptográfico SHA-256 con salt por usuario, consultas parametrizadas anti-SQLi, validación de entradas, sesión controlada y exclusión de credenciales en `.gitignore` |
| Procesos | Hilos secundarios con `ExecutorService` + `Handler` y `Service` local para confirmación/estado de pedidos |
| Sensores | `SensorManager` con acelerómetro (detección de agitación para refrescar ofertas + monitor de lectura y respaldo ante ausencia de sensor) |
| GPS y Mapas | `FusedLocationProviderClient` con permisos en tiempo de ejecución y mapa interactivo con marcador del local y punto de retiro |

## Plan de versiones en Git
El desarrollo se ejecuta de forma incremental y verificable por fases:
1. **Fase 1 (completada):** Estructura base Android Studio, tema visual Campo Fresco, `.gitignore` de seguridad y análisis de requisitos.
2. **Fase 2:** Base de datos SQLite y módulo de seguridad (login/registro con SHA-256 + salt).
3. **Fase 3:** Catálogo visual de productos, ofertas del día, detalles y controles UI completos.
4. **Fase 4:** Carrito/pedidos, historial, procesos en segundo plano y sensor acelerómetro.
5. **Fase 5:** Permisos GPS en tiempo de ejecución y mapa interactivo de punto de retiro.
6. **Fase 6:** Verificación final, pruebas y cierre documental.

## Compilación local
1. Abrir la carpeta raíz del repositorio en **Android Studio**.
2. Sincronizar Gradle (JDK 11+ / JBR incluido en Android Studio).
3. Ejecutar desde terminal o IDE:
   ```bash
   ./gradlew assembleDebug
   ```
