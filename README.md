# LevelUP Gaming Backend (Spring Boot + MongoDB Atlas)

API REST de la tienda LevelUP Gaming. Basado en el ejemplo del curso
`BackendMongoSitioFull`. Los productos se guardan en la colección `productos`
de la base de datos `levelup` en MongoDB Atlas. El acceso está protegido con
**Spring Security + JWT** y dos roles: `ADMIN` (una sola cuenta) y `CLIENTE`.

## Requisitos

- JDK 17 o superior
- Maven Wrapper (incluido: `mvnw` / `mvnw.cmd`)
- Una cuenta en MongoDB Atlas (gratis, cluster M0)

## 1. Configurar MongoDB Atlas (una sola vez)

1. Entra a https://cloud.mongodb.com y crea un cluster gratuito **M0**.
2. **Database Access** → *Add New Database User* → usuario y contraseña (rol *Read and write to any database*).
3. **Network Access** → *Add IP Address* → *Allow access from anywhere* (`0.0.0.0/0`) o tu IP actual.
4. **Database** → *Connect* → *Drivers* → copia la cadena de conexión y agrega `/levelup` antes del `?`:

```
mongodb+srv://USUARIO:CONTRASEÑA@cluster0.xxxxx.mongodb.net/levelup?retryWrites=true&w=majority
```

## 2. Ejecutar el backend

**Forma simple (recomendada):** copia `atlas.properties.example` como `atlas.properties`
(en esta misma carpeta), pon tu usuario y contraseña de Atlas y ejecuta:

```sh
./mvnw spring-boot:run
```

`application.properties` importa ese archivo automáticamente. `atlas.properties`
está en `.gitignore`, así la contraseña no se sube a GitHub.

**Alternativa con variable de entorno.** En macOS / Linux:

```sh
export MONGODB_URI="mongodb+srv://USUARIO:CONTRASEÑA@cluster0.xxxxx.mongodb.net/levelup?retryWrites=true&w=majority"
./mvnw spring-boot:run
```

Windows (PowerShell):

```powershell
$env:MONGODB_URI="mongodb+srv://USUARIO:CONTRASEÑA@cluster0.xxxxx.mongodb.net/levelup?retryWrites=true&w=majority"
.\mvnw.cmd spring-boot:run
```

Espera el mensaje `Started LevelUpApplication`. La primera vez verás también
`Se insertaron 10 productos iniciales en MongoDB.`: si la colección está vacía,
`CargaInicialDatos` copia `src/main/resources/data/productos.json` a Atlas.
Si ya hay productos, no toca nada.

Sin `MONGODB_URI` el backend intenta conectarse a un MongoDB local
(`mongodb://localhost:27017/levelup`).

## 3. Cuenta de administrador y clave JWT

Al iniciar, `CargaAdministrador` revisa si existe un usuario con rol `ADMIN`. Si no
existe, crea **una única** cuenta de administrador con estos valores de
`application.properties`:

| Propiedad | Uso |
| --- | --- |
| `app.admin.correo` | Correo para iniciar sesión como administrador |
| `app.admin.clave` | Contraseña inicial (se guarda encriptada con BCrypt) |
| `app.jwt.secreto` | Clave secreta (Base64) con que se firman los tokens |
| `app.jwt.expiracion-minutos` | Duración del token (60 minutos) |

Para no usar los valores de ejemplo, ponlos en `atlas.properties` (no se sube a GitHub)
o en las variables de entorno `ADMIN_CORREO`, `ADMIN_CLAVE` y `JWT_SECRETO`. Una clave
segura para `app.jwt.secreto` se genera con `openssl rand -base64 48`.

La contraseña se usa solo la primera vez: si la cuenta `ADMIN` ya existe en Atlas, no se
modifica. Para cambiarla, elimina ese documento en Atlas y reinicia el backend.

## 4. Ver los productos de la base de datos

| Dónde | Dirección |
| --- | --- |
| JSON directo en el navegador | http://localhost:8081/api/productos |
| Un producto | http://localhost:8081/api/productos/1 |
| Swagger UI (probar la API) | http://localhost:8081/swagger-ui.html |
| Contrato OpenAPI | http://localhost:8081/v3/api-docs |
| Datos en Atlas | Atlas → *Data Explorer* → `levelup` → `productos` / `usuarios` |
| Usuarios registrados | Swagger → *Authorize* con un token `ADMIN` → `GET /api/usuarios` |

## Seguridad: autenticación con JWT

| Petición | Sin token | Token `CLIENTE` | Token `ADMIN` |
| --- | --- | --- | --- |
| `GET /api/productos`, `GET /api/productos/{id}` | 200 | 200 | 200 |
| `POST /api/usuarios` (registro) | 201 | 201 | 201 |
| `POST /api/auth/login` | 200 / 401 | — | — |
| `GET /api/auth/me`, `POST /api/auth/refresh` | 401 | 200 | 200 |
| `POST`, `PUT`, `DELETE /api/productos` | 401 | 403 | 200 / 201 / 204 |
| `GET`, `DELETE /api/usuarios` | 401 | 403 | 200 / 204 |

1. `POST /api/auth/login` con `{"correo": "...", "clave": "..."}` compara la clave con el
   hash BCrypt y responde `{ token, tipo: "Bearer", expiraEn, usuario }`.
2. El cliente envía el token en cada petición: `Authorization: Bearer <token>`.
3. `FiltroJwt` verifica la firma y el vencimiento, y entrega a Spring Security el correo y
   el rol (`ROLE_ADMIN` o `ROLE_CLIENTE`).
4. `ConfiguracionSeguridad` decide qué rutas son públicas y cuáles exigen `ADMIN`. Los
   errores se responden en JSON: `401 {"error": "Debes iniciar sesión..."}`, `401 {"error":
   "La sesión expiró..."}`, `401 {"error": "Token inválido."}` y `403 {"error": "No tienes
   permisos..."}`.
5. La sesión es *stateless*: el servidor no guarda sesiones; toda la información va
   firmada dentro del token.

**Probar en Swagger:** ejecuta `POST /api/auth/login` con la cuenta de administrador,
copia el `token`, presiona **Authorize** (candado), pégalo y prueba los endpoints protegidos.

### Autenticación (`/api/auth`)

| Método | Ruta | Descripción | Respuesta |
| --- | --- | --- | --- |
| POST | `/api/auth/login` | Inicia sesión y entrega el token JWT | 200 / 400 / 401 |
| GET | `/api/auth/me` | Datos del usuario dueño del token | 200 / 401 |
| POST | `/api/auth/refresh` | Entrega un token nuevo antes de que venza | 200 / 401 |

## Endpoints

| Método | Ruta | Descripción | Respuesta |
| --- | --- | --- | --- |
| GET | `/api/productos` | Lista todos los productos ordenados por id (público) | 200 |
| GET | `/api/productos/{id}` | Un producto (público) | 200 / 404 |
| POST | `/api/productos` | Crea un producto, id automático (solo ADMIN) | 201 / 400 / 401 / 403 |
| PUT | `/api/productos/{id}` | Actualiza nombre, categoría, marca, precio y stock (solo ADMIN) | 200 / 400 / 401 / 403 / 404 |
| DELETE | `/api/productos/{id}` | Elimina un producto (solo ADMIN) | 204 / 401 / 403 / 404 |

Campos de `Producto`: `id`, `nombre`, `categoria`, `marca`, `precio` (CLP), `stock`, `imagen`.

### Usuarios (colección `usuarios`)

| Método | Ruta | Descripción | Respuesta |
| --- | --- | --- | --- |
| GET | `/api/usuarios` | Lista los usuarios sin contraseña, del más reciente al más antiguo (solo ADMIN) | 200 / 401 / 403 |
| POST | `/api/usuarios` | Registra un usuario `CLIENTE` desde "Crea tu cuenta" (público) | 201 / 400 / 409 |
| DELETE | `/api/usuarios/{id}` | Elimina un usuario (solo ADMIN; la cuenta ADMIN no se puede eliminar) | 204 / 401 / 403 / 404 / 409 |

Campos de `Usuario`: `id` (ObjectId de Mongo), `nombre`, `rut`, `telefono`, `correo`,
`clave` (solo se recibe), `rol` (`CLIENTE` o `ADMIN`) y `fechaRegistro`. El registro
público siempre crea cuentas `CLIENTE`.

- El backend repite las validaciones del formulario (RUT sin puntos con guion, teléfono
  de 9 números, correo con @ y punto, contraseña de 6 caracteres o más) → 400.
- El correo y el RUT no se pueden repetir → 409.
- La contraseña se guarda encriptada con **BCrypt** (`PasswordEncoder` de Spring Security):
  en Atlas se ve como `$2a$10$...` y la API nunca la devuelve.

## Estructura (capas)

- `controller/`: `ProductosController`, `UsuariosController` y `AuthController` reciben las peticiones HTTP y documentan la API para Swagger.
- `service/`: reglas de negocio (validaciones, id siguiente, encriptar contraseñas).
- `repository/`: acceso a MongoDB con Spring Data (`MongoRepository`).
- `model/`: documentos de las colecciones `productos` y `usuarios`.
- `security/JwtService`: crea y valida los tokens JWT (librería jjwt, firma HMAC-SHA256).
- `security/FiltroJwt`: lee el header `Authorization` en cada petición.
- `security/ConfiguracionSeguridad`: rutas públicas y protegidas, roles, BCrypt y respuestas 401/403.
- `config/CargaInicialDatos`: carga inicial del catálogo si la colección está vacía.
- `config/CargaAdministrador`: crea la única cuenta `ADMIN` si no existe.

## Integración con el frontend

`LevelUP-Gaming-React-main` consulta esta API a través del proxy de Vite
(`/api` → `http://localhost:8081`). Si cambias el puerto en
`application.properties`, actualiza también `vite.config.js`.
