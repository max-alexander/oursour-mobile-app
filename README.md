# Oursour

Monorepo con el backend y la app móvil.

```
backend/   API REST — Spring Boot 4 (Java 21) + Oracle + Flyway
mobile/    App Android — Kotlin + Jetpack Compose + Retrofit
```

## Backend

Microservicios Spring Boot 4 (Java 21) + Spring Cloud. Cada servicio es un proyecto Maven independiente.

| Servicio           | Puerto | Rutas en el gateway                | Schema Oracle |
|--------------------|--------|------------------------------------|---------------|
| `eureka-server`    | 8761   | — (dashboard en http://localhost:8761) | —         |
| `api-gateway`      | 8080   | punto de entrada único             | —             |
| `usuario-service`  | 8081   | `/api/auth/**`, `/api/usuarios/**` | `usuario`     |
| `catalogo-service` | 8082   | `/api/catalogo/**`                 | `catalogo`    |
| `receta-service`   | 8083   | `/api/recetas/**`                  | `receta`      |
| `pedido-service`   | 8084   | `/api/pedidos/**`                  | `pedido`      |

Requisitos: JDK 21 y Docker (para Oracle local).

```bash
cd backend
docker compose up -d                          # Oracle Free en localhost:1521, crea un schema por servicio
(cd eureka-server && ./mvnw spring-boot:run)  # primero Eureka
(cd api-gateway && ./mvnw spring-boot:run)
(cd usuario-service && ./mvnw spring-boot:run) # ídem para catalogo, receta y pedido
```

Si Docker u Oracle dan problemas, cada servicio (menos eureka y gateway) se puede levantar con **H2 en memoria**:

```bash
(cd usuario-service && ./mvnw spring-boot:run -Dspring-boot.run.profiles=h2)
```

> Gradle y Maven necesitan **Java 21** (no 25/26). En Mac: `export JAVA_HOME=/opt/homebrew/opt/openjdk@21`.

Cada servicio se configura con variables de entorno (defaults en su `application.properties`):

| Variable      | Default                                       |
|---------------|-----------------------------------------------|
| `SERVER_PORT` | ver tabla                                     |
| `EUREKA_URL`  | `http://localhost:8761/eureka/`               |
| `DB_URL`      | `jdbc:oracle:thin:@//localhost:1521/FREEPDB1` |
| `DB_USERNAME` / `DB_PASSWORD` | nombre del schema del servicio |
| `JWT_SECRET`  | clave de desarrollo (debe ser igual en `usuario-service` y `api-gateway`) |

Las tablas y los datos ficticios iniciales los crea **Flyway** (`<servicio>/src/main/resources/db/migration`).
El script `backend/db/init/01_schemas.sql` solo corre al crear el volumen (`oursour3_oracle-data`); si el volumen es de una versión anterior
(error `Migration checksum mismatch`): `docker compose down -v` (borra los datos de Oracle).

### Arquitectura de cada servicio

`controller` (recibe la petición HTTP) → `service` (lógica de negocio) → `repository` (JPA) → tabla de Oracle.
Los errores se devuelven como `{"mensaje": "..."}` (`exception/ManejadorErrores`).

### Seguridad (JWT + roles)

1. `usuario-service` registra (contraseña con **BCrypt**) e inicia sesión; responde un **JWT** con el correo y el rol.
2. La app envía `Authorization: Bearer <token>` en cada petición.
3. El **api-gateway** valida el token (`security/JwtFiltro`) y aplica las reglas por rol (`config/SecurityConfig`).
   A los servicios les pasa el correo en el header `X-Usuario-Email`.

| Quién | Puede |
|---|---|
| Invitado (sin token) | registro, login, ver catálogo y recetas, recomendar recetas |
| CONSUMIDOR | lo anterior + crear y ver sus pedidos |
| ADMINISTRADOR | todo + crear/editar/eliminar catálogo y recetas, métricas, cambiar estado de pedidos |

### Endpoints (todos por el gateway, `http://localhost:8080`)

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| POST | `/api/auth/registro` | público | Crear cuenta → token |
| POST | `/api/auth/login` | público | Iniciar sesión → token |
| GET | `/api/catalogo/ingredientes` · `/{id}` | público | Ingredientes |
| POST/PUT/DELETE | `/api/catalogo/ingredientes[/{id}]` | ADMIN | CRUD ingredientes |
| GET | `/api/catalogo/productos` · `/{id}` | público | Productos Our Sour |
| POST/PUT/DELETE | `/api/catalogo/productos[/{id}]` | ADMIN | CRUD productos |
| GET | `/api/recetas` · `/{id}` | público | Recetas (ver el detalle suma a métricas) |
| POST | `/api/recetas/recomendar` | público | **Motor de recomendación** `{"ingredientes":[10,1,62]}` |
| POST/PUT/DELETE | `/api/recetas[/{id}]` | ADMIN | CRUD recetas |
| GET/DELETE | `/api/recetas/metricas` | ADMIN | Métricas / reiniciarlas |
| POST | `/api/pedidos` | sesión | Crear pedido (revisa stock y lo descuenta) |
| GET | `/api/pedidos/mis-pedidos` | sesión | Pedidos del usuario |
| GET | `/api/pedidos` | ADMIN | Todos los pedidos |
| PUT | `/api/pedidos/{id}/estado` | ADMIN | `{"estado":"En preparación"}` |

`pedido-service` llama a `catalogo-service` directo por Eureka (`client/CatalogoClient`) para leer precios y descontar stock.

### Modelo de datos (MER)

```mermaid
erDiagram
    USUARIOS { number id PK
               varchar nombre
               varchar email UK
               varchar password "BCrypt"
               varchar rol }
    INGREDIENTES { number id PK
                   varchar nombre
                   varchar categoria }
    PRODUCTOS { number id PK
                varchar nombre
                varchar descripcion
                number precio
                number stock
                number ingrediente_id FK }
    RECETAS { number id PK
              varchar titulo
              varchar tipo
              varchar descripcion
              number producto_id "-> productos" }
    RECETA_INGREDIENTES { number receta_id FK
                          number ingrediente_id "-> ingredientes"
                          varchar cantidad }
    RECETA_PASOS { number receta_id PK
                   number orden PK
                   varchar paso }
    EVENTOS { number id PK
              varchar tipo
              varchar valor
              timestamp fecha }
    PEDIDOS { number id PK
              varchar usuario_email "-> usuarios"
              timestamp fecha
              varchar tipo_entrega
              varchar direccion
              number subtotal
              number despacho
              number total
              varchar estado }
    PEDIDO_ITEMS { number pedido_id FK
                   number producto_id "-> productos"
                   varchar nombre
                   number precio
                   number cantidad }
    INGREDIENTES ||--o{ PRODUCTOS : "representa"
    RECETAS ||--|{ RECETA_INGREDIENTES : "lleva"
    RECETAS ||--|{ RECETA_PASOS : "tiene"
    PEDIDOS ||--|{ PEDIDO_ITEMS : "contiene"
```

Cada microservicio tiene su propio schema; las relaciones entre servicios (ej. `recetas.producto_id`) se guardan como id, sin llave foránea.

### Pruebas

```bash
(cd usuario-service && ./mvnw test)   # ídem en cada servicio
```

Pruebas unitarias con JUnit + Mockito (`*ServiceTest`, `MotorRecomendacionTest`) y de integración con H2 + Flyway (`*ApplicationTests`). En el gateway se prueban las reglas de seguridad (401/403).

## Mobile

Abrir la carpeta `mobile/` en Android Studio y ejecutar en un emulador (minSdk 26), con el backend corriendo.

App en Kotlin + Jetpack Compose + Material 3, arquitectura **MVVM**, **Retrofit** (backend), **Room** (base de datos local),
Navigation Compose y lectura de QR con ZXing.

- **Backend:** todo pasa por el API Gateway. La URL está en `mobile/gradle.properties` (`API_URL`):
  emulador `http://10.0.2.2:8080/`, celular físico `http://<IP del PC en la misma Wi-Fi>:8080/`.
- **Room (local):** sesión con el token JWT, carro de compras, ingredientes frecuentes, copia de los pedidos y de los usuarios.
- Guía de paquetes, base de datos, QR y guion del video: [`mobile/docs/GUIA_APP.md`](mobile/docs/GUIA_APP.md)
- Códigos QR de prueba: [`mobile/docs/qr/`](mobile/docs/qr/)
- Admin de prueba: `admin@oursour.cl` / `admin123` · Tarjeta sandbox: `4242 4242 4242 4242` aprueba, terminada en `0000` rechaza

### APK release firmado

1. Copiar `oursour-release.jks` y `keystore.properties` a `mobile/` (no se suben a GitHub).
2. Ajustar `API_URL` en `mobile/gradle.properties` a la IP donde correrá el backend.
3. `cd mobile && ./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk`
