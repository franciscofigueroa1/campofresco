# Campo Fresco

Aplicación móvil Android nativa en **Java 11** para la verdulería **Campo Fresco**: catálogo agrícola con fotografía y origen, favoritos en SQLite v2, cupones de descuento con boleta desglosada, sensor acelerómetro, procesos en segundo plano y retiro con GPS sobre OpenStreetMap.

**Demo web y documentación interactiva:** https://franciscofigueroa1.github.io/campofresco/

## Características principales
- **Catálogo editorial y ofertas diarias:** 10 productos agrícolas con fotografías integradas en `drawable-nodpi` (resueltas en tiempo de compilación), banner rotativo "Cosecha Destacada de Hoy", chips por categoría y favoritos, `Spinner` de ordenamiento, buscador en vivo, tabla comparativa de descuentos (`TableLayout`) y control inline `- / cant / +` por tarjeta.
- **Pedidos, cupones y boleta:** validación real de stock dentro de transacciones SQLite, cupones promocionales (`CAMPO10`, `FRESCO15`, `COSECHA500`), resumen estilo comprobante y botón **Repetir pedido** en el historial.
- **GPS y mapa interactivo:** solicitud de permisos en tiempo de ejecución, lectura con `FusedLocationProviderClient` y respaldo nativo `LocationManager`, OpenStreetMap (`osmdroid`) sin API Key privada, marcadores vectoriales diferenciados, distancia Haversine y estimación de traslado a pie/auto.
- **Seguridad y perfil de cliente:** contraseñas cifradas con `PBKDF2WithHmacSHA256` y salt aleatorio de 16 bytes, comparación en tiempo constante, indicador de fortaleza al registrarse, bloqueo temporal tras 5 intentos fallidos, cambio seguro de clave en `PerfilActivity`, consultas SQL parametrizadas, actividades internas no exportadas y `data_extraction_rules.xml`.
- **Procesos y sensores:** hilos en segundo plano con `PedidoExecutor`, servicio programado `PedidoProcesoService` (`ScheduledExecutorService` con broadcast `RECEIVER_NOT_EXPORTED` y progreso visual de 3 etapas en el historial) y `AcelerometroHelper` para rotar la oferta destacada al agitar el equipo.
- **Identidad visual propia:** tipografías offline embebidas en `res/font` (`Fraunces`, `DM Sans`, `IBM Plex Mono`), paleta de papel lino, kraft, tinta verde bosque y terracota e iconografía vectorial nativa.

## Documentación
- [Análisis de Requisitos y Arquitectura](docs/ANALISIS_REQUISITOS.md)
- [Sitio interactivo del proyecto (GitHub Pages)](https://franciscofigueroa1.github.io/campofresco/)

## Arquitectura de módulos

| Paquete | Clases principales |
|---|---|
| `ui` | `LoginActivity`, `MainActivity`, `DetalleProductoActivity`, `PedidoActivity`, `MapaRetiroActivity`, `HistorialPedidosActivity`, `PerfilActivity`, adaptadores y utilidades visuales |
| `data` | `CampoFrescoDbHelper` (SQLite v2, 5 tablas), `UsuarioDao`, `ProductoDao`, `FavoritoDao`, `PedidoDao`, `CarritoManager` |
| `security` | `SeguridadUtils`, `SessionManager` |
| `service` | `PedidoExecutor`, `PedidoProcesoService` |
| `sensor` | `AcelerometroHelper` |
| `util` | `UbicacionUtils`, `CuponUtils` |

## Cuenta de prueba precargada
En la primera ejecución, SQLite crea automáticamente una cuenta de demostración con contraseña cifrada:
- **Correo:** `cliente@campofresco.cl`
- **Contraseña:** `Campo2026`

## Compilación y pruebas
No requiere claves privadas ni servicios externos para compilar y ejecutarse.

```bash
git clone https://github.com/franciscofigueroa1/campofresco.git
cd campofresco
./gradlew testDebugUnitTest assembleDebug lintDebug
```
