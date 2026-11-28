# Our Sour Mobile – Guía de la app (Prueba 3)

App Android en **Kotlin + Jetpack Compose + Material 3**, arquitectura **MVVM**.
La app se conecta al **backend** (microservicios Spring Boot) con **Retrofit** a través del API Gateway, enviando el **token JWT** en cada petición. **Room** guarda la sesión, el carro, los ingredientes frecuentes y una copia de los pedidos.

## Paquetes (`cl.oursour.mobile`)

| Paquete | Responsabilidad |
|---|---|
| `MainActivity.kt` | Punto de entrada. Aplica el tema y carga `AppNavigation`. |
| `model/` | Clases de datos del dominio: `Ingrediente`, `Receta`, `Producto`, `Usuario` y sus enums. |
| `data/local/` | Base de datos **Room**: `AppDatabase` (singleton), `entity/` (tablas) y `dao/` (consultas). |
| `data/repository/` | `CatalogoRepository`: catálogo descargado del backend + llamadas al motor de recomendación y CRUD del admin. `UsuarioRepository`: login/registro (backend) + copia local (Room). `SesionUsuario`: usuario conectado y su token. |
| `data/remote/` | `ApiService` (todos los endpoints), `ApiClient` (Retrofit + interceptor que agrega el token + mensajes de error) y `Dtos` (JSON). |
| `navigation/` | `Routes` (nombres de rutas) y `AppNavigation` (NavHost con todas las pantallas). |
| `view/` | Pantallas Compose del consumidor. `view/admin/` pantallas del administrador. `view/components/` componentes reutilizables. |
| `viewmodel/` | Un ViewModel por pantalla/flujo. Guardan el estado (`mutableStateOf`) y la lógica. |
| `ui/theme/` | Colores, tipografía y tema Material 3 con la paleta Our Sour. |
| `util/` | Formato de precios/fechas y reglas de despacho. |

## Dependencias

| Dependencia | Para qué |
|---|---|
| Compose BOM + Material 3 | Interfaz gráfica |
| `material-icons-extended` | Iconos |
| `navigation-compose` | Navegación entre pantallas |
| `lifecycle-viewmodel-compose` | `viewModel()` dentro de Compose |
| `room-runtime`, `room-ktx`, `room-compiler` (KSP) | Base de datos local SQLite |
| `zxing-android-embedded` | Leer QR con la cámara y generar imágenes QR |
| Retrofit / OkHttp / Gson | Conexión al backend (API REST) |

## Base de datos local (Room) – `oursour.db`

| Tabla | Uso |
|---|---|
| `usuarios` | Copia local de los usuarios que iniciaron sesión (sin contraseña) |
| `sesion` | Usuario conectado y su **token JWT** (para no pedir login al reabrir) |
| `ingredientes_frecuentes` | Ingredientes marcados con ⭐ en Mi Despensa |
| `carrito` | Productos del carro (persiste al cerrar la app) |
| `pedidos` | Copia local de los pedidos creados en el backend (se ven sin conexión) |

Los DAO devuelven `Flow`, y las pantallas los leen con `collectAsState()`, así que la UI se actualiza sola cuando cambia la tabla.

## Lectura de QR

`EscanerQrScreen` usa `rememberLauncherForActivityResult(ScanContract())` de ZXing. Formato de los códigos:

- `OURSOUR:PRODUCTO:<id>` → abre el detalle del producto
- `OURSOUR:RECETA:<id>` → abre la receta
- `OURSOUR:INGREDIENTE:<id>` → lo guarda en ingredientes frecuentes (Room)

La interpretación está en `EscanerQrViewModel.procesarCodigo()`. Los QR de prueba están en `docs/qr/`. Además, el detalle de producto y el de receta generan su propio QR (`QrImagen` en `components/`).

## Cuentas de prueba

- **Administrador:** `admin@oursour.cl` / `admin123` (botón "Acceso administrador")
- **Consumidor:** crear una cuenta en "Regístrate", o entrar como invitado
- **Tarjeta sandbox:** `4242 4242 4242 4242` aprueba · cualquier tarjeta terminada en `0000` es rechazada

## Guion sugerido para el video (≤ 7 min)

Antes de grabar: `docker compose up -d` en `backend/`, levantar los 6 servicios y esperar ~3 min. Tener abiertos el dashboard de Eureka (http://localhost:8761), Android Studio con Logcat (filtro `okhttp`) y App Inspection.

1. **(0:00–0:40) Arquitectura.** Mostrar Eureka con los 5 servicios registrados. Explicar: la app solo habla con el API Gateway (8080); cada microservicio tiene su schema en Oracle y sus tablas las crea Flyway.
2. **(0:40–1:40) Registro y login con JWT.** Crear cuenta (mostrar validaciones y el error "Ya existe una cuenta con ese correo"). En Logcat mostrar la respuesta con el `token`. Explicar BCrypt en `UsuarioService` y que el gateway valida el token (`JwtFiltro`).
3. **(1:40–2:40) Despensa y motor de recomendación.** Marcar ingredientes, guardar ⭐ frecuentes (Room). Ver recetas compatibles: el % lo calcula el backend (`POST /api/recetas/recomendar`, `MotorRecomendacion`).
4. **(2:40–3:20) Detalle de receta.** ✓/✗ ingredientes, pasos, producto Our Sour faltante → "Añadir al carro".
5. **(3:20–4:40) Compra.** Carro (cantidades, envío gratis sobre $50.000) → Despacho → Resumen → Pago sandbox (primero tarjeta `...0000` rechazada, luego `4242...`) → Pedido confirmado → Mis pedidos. Mostrar que el stock bajó en el catálogo (el backend lo descuenta).
6. **(4:40–5:20) Base de datos local.** Cerrar y reabrir la app: sigue la sesión (token en la tabla `sesion`), el carro, los frecuentes y los pedidos. Mostrarlo en App Inspection.
7. **(5:20–5:50) QR.** Escanear un QR de producto, de receta y de ingrediente.
8. **(5:50–6:50) Administrador.** Cerrar sesión → Acceso administrador → crear/editar/eliminar una receta o producto → Métricas (ingredientes más buscados, combinaciones, recetas más consultadas, búsquedas por día). Mencionar que un consumidor recibe 403 en esas rutas.
9. **(6:50–7:00) Cierre:** pruebas unitarias (backend `./mvnw test`, app `ReglasAppTest`) y APK release firmado.

## Preguntas que pueden hacer en la demo en vivo (dónde está cada cosa)

| Funcionalidad | Archivo |
|---|---|
| Motor de recomendación | Backend: `receta-service/.../service/MotorRecomendacion.java` · App: `CatalogoRepository.recomendarRecetas()` |
| Llamadas al backend | `data/remote/ApiService.kt`, `data/remote/ApiClient.kt` (token en el interceptor) |
| Login con JWT | App: `viewmodel/LoginViewModel.kt` · Backend: `usuario-service/.../service/UsuarioService.java`, `JwtService.java` · Validación: `api-gateway/.../security/JwtFiltro.java` |
| Permisos por rol | `api-gateway/.../config/SecurityConfig.java` |
| Rutas y navegación | `navigation/Routes.kt`, `navigation/AppNavigation.kt` |
| Validación de login / registro | `viewmodel/LoginViewModel.kt`, `viewmodel/RegistroViewModel.kt` |
| Costo de despacho | `util/Formato.kt` → `ReglasDespacho` |
| Pago simulado y creación de pedido | `viewmodel/CheckoutViewModel.kt` → `pagar()` · Backend: `pedido-service/.../service/PedidoService.java` |
| Lógica del carro | `viewmodel/CarritoViewModel.kt` |
| Métricas (consultas GROUP BY) | Backend: `receta-service/.../repository/EventoRepository.java` · App: `viewmodel/MetricasViewModel.kt` |
| Colores de la app | `ui/theme/Color.kt` |
