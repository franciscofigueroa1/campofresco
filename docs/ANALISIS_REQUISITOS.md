# Análisis de Requisitos y Objetivos: Verdulería "Campo Fresco"

## 1. Contexto y problema
La verdulería "Campo Fresco" necesita ofrecer a sus clientes una aplicación móvil Android para consultar ofertas vigentes, revisar productos agrícolas con imágenes, ingresar pedidos desde el teléfono y señalar la ubicación exacta de retiro mediante GPS.

## 2. Objetivos

### 2.1 Objetivo general
Construir una aplicación móvil nativa en Android (Java) para la verdulería Campo Fresco que integre catálogo visual de productos, gestión persistente de pedidos en SQLite, seguridad de acceso, procesos en segundo plano, uso de sensores y ubicación de retiro con GPS y mapas.

### 2.2 Objetivos específicos
1. Implementar varias `Activities` que envíen y reciban información de forma controlada mediante `Intent` y `ActivityResultLauncher`.
2. Construir interfaces con `ConstraintLayout`, `LinearLayout`, `TableLayout`, `ScrollView`, `RecyclerView`, `CardView`, `Spinner`, `TextView`, `EditText` y `Button`.
3. Persistir usuarios, productos, ofertas y pedidos en una base de datos SQLite local operativa sin configuraciones externas.
4. Aplicar controles de seguridad: contraseñas cifradas (PBKDF2WithHmacSHA256 + salt), bloqueo por intentos fallidos, consultas parametrizadas, validación de entradas y protección de actividades internas.
5. Ejecutar tareas de procesamiento de pedidos fuera del hilo principal mediante `ExecutorService` y un `Service` local.
6. Integrar el sensor acelerómetro del dispositivo con control de errores cuando el equipo no cuente con el sensor.
7. Obtener coordenadas GPS con permisos en tiempo de ejecución y mostrar en un mapa el local junto al punto de retiro seleccionado.
8. Mantener control de versiones ordenado en Git con commits separados por módulo funcional.

## 3. Requisitos Funcionales (RF)

| Código | Nombre | Descripción |
|---|---|---|
| RF-01 | Registro e inicio de sesión | El cliente puede crear cuenta o iniciar sesión validando correo, contraseña segura (cifrada con salt) y sesión persistente. |
| RF-02 | Catálogo visual y ofertas | La aplicación muestra frutas, verduras y ofertas del día con imagen, precio normal, precio oferta, unidad y stock disponible. |
| RF-03 | Filtro y tabla de ofertas | El usuario puede filtrar productos por categoría con un `Spinner` y revisar una tabla resumen de ofertas en un `TableLayout`. |
| RF-04 | Detalle de producto | Al tocar un producto del listado, se abre su pantalla de detalle recibiendo los datos por `Intent` para elegir cantidad y agregarlo al pedido. |
| RF-05 | Pedidos e historial | El cliente revisa su pedido, selecciona horario de retiro, guarda la orden en SQLite en una transacción y consulta el historial guardado. |
| RF-06 | GPS y mapa de retiro | El usuario solicita permisos de ubicación, obtiene sus coordenadas actuales y selecciona o confirma en el mapa el punto de retiro. |
| RF-07 | Sensor acelerómetro | Al agitar el teléfono se actualizan las ofertas destacadas y se muestra el estado del sensor en pantalla, sin cerrarse si no existe hardware. |
| RF-08 | Procesos en segundo plano | El registro y seguimiento de estado del pedido se ejecutan en segundo plano mediante `ExecutorService` y un `Service` local. |

## 4. Requisitos No Funcionales (RNF)

| Código | Categoría | Descripción |
|---|---|---|
| RNF-01 | Compatibilidad | Android 8.0 (API 26) o superior, compilado con SDK 37 y Java 11. |
| RNF-02 | Seguridad | Cero contraseñas en texto plano, cero llaves o archivos privados subidos al repositorio y todas las consultas SQL parametrizadas. |
| RNF-03 | Operación directa | La base de datos SQLite y el mapa funcionan inmediatamente al compilar el repositorio, sin depender de credenciales externas. |
| RNF-04 | Usabilidad | Formularios con mensajes de error claros, buen contraste y manejo limpio de permisos denegados. |
| RNF-05 | Mantenibilidad | Separación por paquetes (`model`, `security`, `data`, `service`, `sensor`, `ui`) y commits ordenados en Git. |

## 5. Modelo de datos (SQLite)

1. `usuarios`: `id`, `nombre`, `correo` (UNIQUE), `password_hash`, `password_salt`, `creado_en`.
2. `productos`: `id`, `nombre`, `categoria`, `descripcion`, `precio_normal`, `precio_oferta`, `en_oferta`, `unidad`, `imagen_res`, `stock`.
3. `pedidos`: `id`, `usuario_id`, `fecha`, `horario_retiro`, `total`, `estado`, `latitud`, `longitud`, `direccion_retiro`, `notas`.
4. `detalle_pedido`: `id`, `pedido_id`, `producto_id`, `nombre_producto`, `cantidad`, `precio_unitario`, `subtotal`.

## 6. Correspondencia con la rúbrica de evaluación

| Criterio (10 pts) | Implementación en el proyecto |
|---|---|
| 1. Creación de Activitys | `LoginActivity`, `MainActivity`, `DetalleProductoActivity`, `PedidoActivity`, `MapaRetiroActivity`, `HistorialPedidosActivity` |
| 2. Creación de procesos | `PedidoExecutor` (`ExecutorService` + `Handler`) y `PedidoProcesoService` |
| 3. Trabajo con sensores | `AcelerometroHelper` (`SensorManager`, acelerómetro) |
| 4. Programación de GPS y Mapas | `MapaRetiroActivity` (`FusedLocationProviderClient` + mapa interactivo) |
| 5. Elementos de seguridad | `SeguridadUtils`, `SessionManager`, bloqueo de fuerza bruta, SQL parametrizado y actividades internas no exportadas |
| 6. Elementos de UI | `ConstraintLayout`, `LinearLayout`, `TableLayout`, `ScrollView`, `RecyclerView`, `CardView`, `Spinner`, `TextView`, `EditText`, `Button` |
| 7. Programación Base de datos | `CampoFrescoDbHelper`, `UsuarioDao`, `ProductoDao`, `PedidoDao` |
| 8. Proyecto integral y Git | App completa Campo Fresco, documentación y control de versiones progresivo |
