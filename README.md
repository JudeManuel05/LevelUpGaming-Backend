# LevelUP Gaming Backend (Spring Boot + MongoDB Atlas)

API REST de la tienda LevelUP Gaming. Basado en el ejemplo del curso
`BackendMongoSitioFull`. Los productos se guardan en la colección `productos`
de la base de datos `levelup` en MongoDB Atlas.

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

## 3. Ver los productos de la base de datos

| Dónde | Dirección |
| --- | --- |
| JSON directo en el navegador | http://localhost:8081/api/productos |
| Un producto | http://localhost:8081/api/productos/1 |
| Swagger UI (probar la API) | http://localhost:8081/swagger-ui.html |
| Contrato OpenAPI | http://localhost:8081/v3/api-docs |
| Datos en Atlas | Atlas → *Data Explorer* → `levelup` → `productos` / `usuarios` |
| Usuarios registrados | http://localhost:8081/api/usuarios |

## Endpoints

| Método | Ruta | Descripción | Respuesta |
| --- | --- | --- | --- |
| GET | `/api/productos` | Lista todos los productos ordenados por id | 200 |
| GET | `/api/productos/{id}` | Un producto | 200 / 404 |
| POST | `/api/productos` | Crea un producto (id automático) | 201 / 400 |
| PUT | `/api/productos/{id}` | Actualiza nombre, categoría, marca, precio y stock | 200 / 400 / 404 |
| DELETE | `/api/productos/{id}` | Elimina un producto | 204 / 404 |

Campos de `Producto`: `id`, `nombre`, `categoria`, `marca`, `precio` (CLP), `stock`, `imagen`.

### Usuarios (colección `usuarios`)

| Método | Ruta | Descripción | Respuesta |
| --- | --- | --- | --- |
| GET | `/api/usuarios` | Lista los usuarios (sin contraseña), del más reciente al más antiguo | 200 |
| POST | `/api/usuarios` | Registra un usuario desde el formulario "Crea tu cuenta" | 201 / 400 / 409 |
| DELETE | `/api/usuarios/{id}` | Elimina un usuario | 204 / 404 |

Campos de `Usuario`: `id` (ObjectId de Mongo), `nombre`, `rut`, `telefono`, `correo`,
`clave` (solo se recibe), `rol` (`CLIENTE`) y `fechaRegistro`.

- El backend repite las validaciones del formulario (RUT sin puntos con guion, teléfono
  de 9 números, correo con @ y punto, contraseña de 6 caracteres o más) → 400.
- El correo y el RUT no se pueden repetir → 409.
- La contraseña se guarda encriptada con **BCrypt** (`spring-security-crypto`): en Atlas
  se ve como `$2a$10$...` y la API nunca la devuelve.

## Estructura (capas)

- `controller/ProductosController`: recibe las peticiones HTTP y documenta la API para Swagger.
- `service/ProductosService`: reglas de negocio (validaciones, id siguiente).
- `repository/RepositorioProductos`: acceso a MongoDB con Spring Data (`MongoRepository`).
- `model/Producto`: documento de la colección `productos`.
- `config/CargaInicialDatos`: carga inicial del catálogo si la colección está vacía.

## Integración con el frontend

`LevelUP-Gaming-React-main` consulta esta API a través del proxy de Vite
(`/api` → `http://localhost:8081`). Si cambias el puerto en
`application.properties`, actualiza también `vite.config.js`.
