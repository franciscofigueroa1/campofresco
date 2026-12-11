# Análisis de Requisitos y Arquitectura: Verdulería "Campo Fresco"

## 1. Contexto y problema
La verdulería **Campo Fresco** requiere una aplicación móvil Android para que sus clientes puedan consultar ofertas vigentes, revisar productos agrícolas con fotografías claras, ingresar pedidos desde el teléfono y señalar la ubicación exacta de retiro mediante GPS.

## 2. Objetivos

### 2.1 Objetivo general
Diseñar y construir una aplicación móvil nativa en Android (Java) para la verdulería Campo Fresco que integre catálogo visual de productos, gestión persistente de pedidos en SQLite, seguridad de acceso, procesos en segundo plano, integración de sensores y ubicación de retiro con GPS y mapas.

### 2.2 Objetivos específicos
1. Implementar múltiples `Activities` que intercambien datos de forma estructurada mediante `Intent` y `ActivityResultLauncher`.
2. Construir interfaces claras combinando `ConstraintLayout`, `LinearLayout`, `TableLayout`, `ScrollView`, `RecyclerView`, `CardView`, `Spinner`, `TextView`, `EditText`, `Button`, tipografías embebidas y módulos reutilizables.
3. Persistir usuarios, productos, ofertas y pedidos en una base de datos SQLite local operativa sin configuraciones privadas externas.
4. Aplicar controles reales de seguridad: contraseñas cifradas (`PBKDF2WithHmacSHA256` + salt), bloqueo por intentos fallidos, consultas parametrizadas, validación de formularios y actividades internas no exportadas.
5. Ejecutar lectura/escritura de pedidos y avance de estados fuera del hilo principal mediante `ExecutorService` y un `Service` local programado.
6. Integrar el sensor acelerómetro del dispositivo con control seguro cuando el equipo no cuente con hardware de sensor.
7. Obtener coordenadas GPS con permisos en tiempo de ejecución y mostrar en un mapa interactivo el local junto al punto de retiro seleccionado.
8. Mantener un historial de versiones incremental y ordenado en Git.

## 3. Requisitos Funcionales (RF)

| Código | Nombre | Descripción |
|---|---|---|
| RF-01 | Registro e inicio de sesión | El cliente puede crear cuenta o iniciar sesión validando correo, contraseña segura cifrada con salt y sesión persistente. |
| RF-02 | Catálogo visual y ofertas | La aplicación muestra frutas, verduras y ofertas del día con fotografía, precio normal, precio oferta, unidad y stock disponible. |
| RF-03 | Filtro y tabla de ofertas | El usuario filtra productos por categoría con un `Spinner` y consulta una tabla comparativa de descuentos en `TableLayout`. |
| RF-04 | Detalle de producto | Al seleccionar un producto, se abre su ficha con los datos enviados por `Intent` para escoger cantidad respetando stock real restante. |
| RF-05 | Pedidos e historial | El cliente ajusta su pedido, selecciona horario de retiro, guarda la orden en SQLite en una transacción y consulta el historial guardado. |
| RF-06 | GPS y mapa de retiro | El usuario solicita permisos de ubicación, obtiene coordenadas GPS actuales y fija en el mapa su punto exacto de retiro. |
| RF-07 | Sensor acelerómetro | Al agitar el dispositivo se actualizan las ofertas destacadas y se muestra el estado del sensor sin fallar si no existe hardware. |
| RF-08 | Procesos en segundo plano | El registro y el cambio de estado de cada pedido corren fuera del hilo principal mediante `ExecutorService` y `PedidoProcesoService`. |

## 4. Requisitos No Funcionales (RNF)

| Código | Categoría | Descripción |
|---|---|---|
| RNF-01 | Compatibilidad | Android 8.0 (API 26) o superior, compilado con SDK 37 y Java 11. |
| RNF-02 | Seguridad | Cero contraseñas en texto plano, cero llaves privadas en el repositorio, exclusión de respaldos sensibles (`data_extraction_rules.xml`) y consultas SQL parametrizadas. |
| RNF-03 | Operación directa | La base de datos SQLite, las tipografías y el mapa operan inmediatamente al compilar el repositorio. |
| RNF-04 | Usabilidad | Interfaz con identidad visual coherente, buen contraste, manejo edge-to-edge y mensajes claros ante permisos denegados o falta de stock. |
| RNF-05 | Mantenibilidad | Separación limpia por paquetes (`model`, `security`, `data`, `service`, `sensor`, `ui`, `util`) y pruebas unitarias automatizadas. |

## 5. Modelo de datos (SQLite v2)

1. `usuarios`: `id`, `nombre`, `correo` (UNIQUE), `password_hash`, `password_salt`, `creado_en`.
2. `productos`: `id`, `nombre`, `categoria`, `descripcion`, `precio_normal`, `precio_oferta`, `en_oferta`, `unidad`, `imagen_res`, `stock`, `origen`.
3. `favoritos`: `usuario_id`, `producto_id` (llave primaria compuesta con cascada).
4. `pedidos`: `id`, `usuario_id`, `fecha`, `horario_retiro`, `total`, `estado`, `latitud`, `longitud`, `direccion_retiro`, `notas`.
5. `detalle_pedido`: `id`, `pedido_id`, `producto_id`, `nombre_producto`, `cantidad`, `precio_unitario`, `subtotal`.

## 6. Matriz de arquitectura técnica

| Área técnica | Implementación en el proyecto |
|---|---|
| Navegación y Activities | `LoginActivity`, `MainActivity`, `DetalleProductoActivity`, `PedidoActivity`, `MapaRetiroActivity`, `HistorialPedidosActivity`, `PerfilActivity` |
| Procesamiento asíncrono | `PedidoExecutor` (`ExecutorService` + `Handler`) y `PedidoProcesoService` (`ScheduledExecutorService`) |
| Sensores | `AcelerometroHelper` (`SensorManager`, acelerómetro y detección de fuerza G) |
| GPS y Mapas | `MapaRetiroActivity` (`FusedLocationProviderClient`, respaldo `LocationManager`, `osmdroid` con marcadores propios y `UbicacionUtils`) |
| Seguridad | `SeguridadUtils`, `SessionManager`, fortaleza de clave, cambio seguro de contraseña, bloqueo de fuerza bruta, SQL parametrizado, `data_extraction_rules.xml` y actividades no exportadas |
| Componentes de interfaz | `ConstraintLayout`, `LinearLayout`, `TableLayout`, `ScrollView`, `RecyclerView`, `CardView`, `Spinner`, `TextView`, `EditText`, `Button`, chips, tipografías embebidas (`Fraunces`, `DM Sans`, `IBM Plex Mono`) y módulos reutilizables |
| Persistencia SQLite | `CampoFrescoDbHelper` (v2), `UsuarioDao`, `ProductoDao`, `FavoritoDao`, `PedidoDao` |
| Cupones y pruebas | `CuponUtils` y 6 suites JUnit (`SeguridadUtilsTest`, `CarritoProductoTest`, `SensorProcesoTest`, `UbicacionUtilsTest`, `ProductoOrdenTest`, `CuponUtilsTest`) + Android Lint |
