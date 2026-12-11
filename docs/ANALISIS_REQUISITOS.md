# Análisis de Requisitos y Objetivos — Verdulería "Campo Fresco"

## 1. Contexto y problemática
La verdulería **"Campo Fresco"** necesita modernizar su canal de atención a clientes mediante una aplicación móvil Android. Actualmente los clientes desconocen las ofertas diarias disponibles antes de acercarse al local y no cuentan con un mecanismo ordenado para solicitar pedidos ni especificar con precisión su ubicación de retiro/entrega.

## 2. Objetivos

### 2.1 Objetivo general
Diseñar y construir una aplicación móvil nativa en Android (Java) que permita a los clientes de la verdulería **Campo Fresco** explorar productos agrícolas y ofertas con soporte visual, realizar pedidos persistentes en base de datos y definir su ubicación exacta de retiro mediante GPS y mapas interactivos.

### 2.2 Objetivos específicos
1. Proveer una arquitectura modular con múltiples `Activities` que intercambien datos de forma segura y consistente.
2. Implementar una interfaz gráfica clara que integre `ConstraintLayout`, `LinearLayout`, `TableLayout`, `ScrollView`, `RecyclerView`, `CardView`, `Spinner`, `TextView`, `EditText` y `Button`.
3. Garantizar persistencia local inmediata mediante base de datos SQLite para usuarios, catálogo de productos, ofertas y pedidos históricos.
4. Incorporar medidas concretas de seguridad: autenticación con contraseñas cifradas (SHA-256 + salt), validación de entradas, consultas parametrizadas y cero credenciales sensibles en el repositorio.
5. Integrar ejecución de procesos en segundo plano (procesamiento de pedidos y notificaciones de estado) sin bloquear el hilo principal.
6. Incorporar el uso de sensores del dispositivo (acelerómetro) con degradación controlada en dispositivos sin hardware de sensor.
7. Integrar servicios de ubicación GPS (con solicitud de permisos en tiempo de ejecución) y visualización en mapa con marcador del punto de retiro.
8. Mantener control de versiones estructurado en Git con historial progresivo por módulo funcional.

---

## 3. Requisitos Funcionales (RF)

| Código | Nombre | Descripción |
|---|---|---|
| **RF-01** | Autenticación y seguridad de acceso | El sistema debe permitir registrar cuentas de cliente e iniciar sesión validando credenciales con hash seguro (SHA-256 + salt) y sesión persistida localmente. |
| **RF-02** | Visualización de ofertas y productos | La app debe mostrar el catálogo de frutas, verduras y ofertas del día con imágenes de alta calidad, precio normal, precio oferta, unidad de medida y stock. |
| **RF-03** | Filtrado por categoría y tabla de ofertas | El usuario debe poder filtrar productos mediante un `Spinner` de categorías y revisar un resumen comparativo de ofertas en un `TableLayout`. |
| **RF-04** | Detalle de producto y selección de cantidad | Al seleccionar un producto del `RecyclerView`, la app abre una `Activity` de detalle recibiendo el ID/datos del producto y permite agregarlo al pedido. |
| **RF-05** | Gestión de pedido y persistencia SQLite | El usuario debe poder revisar los ítems de su pedido, elegir horario de retiro, confirmar el pedido y consultarlo posteriormente en el historial almacenado en SQLite. |
| **RF-06** | Integración GPS y mapa de retiro | El cliente debe poder solicitar su ubicación GPS actual (previo permiso en tiempo de ejecución), ver el mapa interactivo con la verdulería y fijar su punto exacto de retiro, retornando coordenadas al pedido. |
| **RF-07** | Integración de sensores | La aplicación debe leer el acelerómetro del equipo para permitir refrescar ofertas agitando el teléfono ("shake") y visualizar estado/lectura en vivo sin fallar si el sensor no existe. |
| **RF-08** | Procesos asíncronos de pedido | Al confirmar un pedido, un proceso en segundo plano y un servicio local deben procesar la orden, calcular totales y emitir actualización de estado sin congelar la UI. |

---

## 4. Requisitos No Funcionales (RNF)

| Código | Categoría | Descripción |
|---|---|---|
| **RNF-01** | Compatibilidad | Compatible con Android 8.0 (API 26) o superior, compilado con SDK 37 y Java 11. |
| **RNF-02** | Seguridad | Prohibido almacenar contraseñas en texto plano o publicar llaves privadas en el repositorio Git. Toda consulta SQL debe usar parámetros enlazados (`?`). |
| **RNF-03** | Operación sin fricción | La base de datos SQLite y los mapas interactivos operan de forma inmediata al clonar y compilar el proyecto, sin requerir configuraciones privadas externas. |
| **RNF-04** | Usabilidad | Interfaz responsive, legible, con contraste adecuado, mensajes claros de validación y retroalimentación visual ante permisos denegados o errores. |
| **RNF-05** | Mantenibilidad | Código Java organizado por paquetes (`data`, `model`, `security`, `service`, `sensor`, `ui`) y commits incrementales documentados en Git. |

---

## 5. Modelo de datos (SQLite)

1. **`usuarios`**: `id`, `nombre`, `correo` (único), `password_hash`, `password_salt`, `creado_en`.
2. **`productos`**: `id`, `nombre`, `categoria`, `descripcion`, `precio_normal`, `precio_oferta`, `en_oferta`, `unidad`, `imagen_res`, `stock`.
3. **`pedidos`**: `id`, `usuario_id`, `fecha`, `horario_retiro`, `total`, `estado`, `latitud`, `longitud`, `direccion_retiro`, `notas`.
4. **`detalle_pedido`**: `id`, `pedido_id`, `producto_id`, `nombre_producto`, `cantidad`, `precio_unitario`, `subtotal`.

---

## 6. Matriz de trazabilidad con la rúbrica de evaluación

| Criterio de rúbrica (10 pts c/u) | Módulos que lo cubren |
|---|---|
| 1. Creación de Activitys | `LoginActivity`, `MainActivity`, `DetalleProductoActivity`, `PedidoActivity`, `MapaRetiroActivity`, `HistorialPedidosActivity` |
| 2. Creación de procesos | `PedidoExecutor` (`ExecutorService` + `Handler`) y `PedidoProcesoService` |
| 3. Trabajo con sensores | `AcelerometroHelper` (`SensorManager`, `Sensor.TYPE_ACCELEROMETER`) |
| 4. Programación de GPS y Mapas | `MapaRetiroActivity` (`FusedLocationProviderClient` + mapa interactivo con marcadores) |
| 5. Elementos de seguridad | `SeguridadUtils` (SHA-256 + salt), `SessionManager`, validadores, SQL parametrizado y `.gitignore` |
| 6. Elementos de UI para interfaces | `ConstraintLayout`, `LinearLayout`, `TableLayout`, `ScrollView`, `RecyclerView`, `CardView`, `Spinner`, `TextView`, `EditText`, `Button` y layouts reutilizables |
| 7. Programación Base de datos | `CampoFrescoDbHelper` + DAOs (`UsuarioDao`, `ProductoDao`, `PedidoDao`) |
| 8. Proyecto integral y Git | App completa "Campo Fresco", documentación de requisitos e historial progresivo de commits |
