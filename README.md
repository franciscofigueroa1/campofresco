# Campo Fresco

Aplicación móvil Android nativa en **Java** para la verdulería **Campo Fresco**: catálogo agrícola con fotografía, ofertas del día, gestión de pedidos en SQLite local y selección de punto de retiro mediante GPS y OpenStreetMap.

**Sitio del proyecto:** https://franciscofigueroa1.github.io/campofresco/

## Qué incluye la aplicación
- **Catálogo y ofertas diarias:** 10 productos agrícolas con fotografías integradas, búsqueda en tiempo real, filtro por categoría (`Spinner`) y tabla comparativa de descuentos (`TableLayout`).
- **Pedidos e historial persistente:** carrito compartido con control real de stock, guardado transaccional en SQLite (`usuarios`, `productos`, `pedidos`, `detalle_pedido`) y seguimiento automático de estado (`Recibido`, `En preparación`, `Listo para retiro`).
- **GPS y mapa interactivo:** permisos de ubicación en tiempo de ejecución, lectura con `FusedLocationProviderClient` y respaldo nativo `LocationManager`, mapa OpenStreetMap (`osmdroid`) sin llaves privadas expuestas y cálculo de distancia Haversine.
- **Seguridad local:** contraseñas cifradas con `PBKDF2WithHmacSHA256` y salt aleatorio de 16 bytes, comparación en tiempo constante, bloqueo temporal tras 5 intentos fallidos, consultas SQL parametrizadas, actividades internas no exportadas y reglas `data_extraction_rules.xml`.
- **Procesos y sensores:** hilos en segundo plano con `ExecutorService`, servicio programado `PedidoProcesoService` (`ScheduledExecutorService`) y controlador de acelerómetro (`AcelerometroHelper`) para refrescar ofertas al agitar el equipo.
- **Identidad visual propia:** tipografías offline embebidas en `res/font` (`Fraunces`, `DM Sans`, `IBM Plex Mono`), paleta de papel lino/kraft y verde bosque e iconos vectoriales nativos.

## Documentación técnica
- [Análisis de Requisitos y Arquitectura](docs/ANALISIS_REQUISITOS.md)

## Arquitectura de módulos

| Módulo | Clases principales |
|---|---|
| Pantallas (`ui`) | `LoginActivity`, `MainActivity`, `DetalleProductoActivity`, `PedidoActivity`, `MapaRetiroActivity`, `HistorialPedidosActivity` |
| Datos (`data`) | `CampoFrescoDbHelper`, `UsuarioDao`, `ProductoDao`, `PedidoDao`, `CarritoManager` |
| Seguridad (`security`) | `SeguridadUtils`, `SessionManager` |
| Procesos (`service`) | `PedidoExecutor`, `PedidoProcesoService` |
| Sensores (`sensor`) | `AcelerometroHelper` |
| Ubicación (`util`) | `UbicacionUtils` |

## Cuenta de prueba precargada
En el primer arranque la base de datos SQLite crea automáticamente una cuenta de demostración con clave cifrada:
- **Correo:** `cliente@campofresco.cl`
- **Contraseña:** `Campo2026`

También es posible crear cuentas nuevas desde la pantalla inicial.

## Compilación y pruebas
No requiere claves privadas ni servicios externos para compilar y ejecutarse.

```bash
git clone https://github.com/franciscofigueroa1/campofresco.git
cd campofresco
./gradlew testDebugUnitTest assembleDebug lintDebug
```
