# CineCampus · API de cine

API REST para la gestión de un cine: cartelera, salas, funciones y compra de boletos con selección de asientos. Construida con Spring Boot y PostgreSQL, con autenticación por JWT y roles de usuario.

## Tecnologías

- Java 21
- Spring Boot 4 (Web MVC, Data JPA, Validation, Security, OAuth2 Resource Server)
- PostgreSQL
- Lombok
- Springdoc OpenAPI (Swagger)
- Gradle

## Funcionalidades

- Registro e inicio de sesión con token JWT.
- Dos roles: **CLIENTE** y **ADMIN**.
- El ADMIN crea géneros, películas, salas y funciones.
- El CLIENTE consulta la cartelera y compra boletos eligiendo función, fila y asiento.
- Un asiento no se puede vender dos veces en la misma función.
- Los usuarios marcados como estudiantes reciben 20% de descuento.
- Los precios y totales se calculan en el servidor.

## Estructura del proyecto

```
src/main/java/cp/campus/cine
├── config        Seguridad (JWT), CORS y Swagger
├── controller    Endpoints REST
├── dto           Datos que entran (Request) y salen (Response)
├── entity        Entidades JPA (tablas)
├── exceptions    Manejo global de errores
├── repository    Acceso a datos con Spring Data JPA
├── service       Lógica de negocio
└── CineApplication.java
```

## Modelo de datos

| Entidad | Descripción |
| --- | --- |
| Genero | Género de película |
| Pelicula | Título, duración, clasificación y género |
| Sala | Nombre, filas, asientos por fila y tipo (2D, 3D, IMAX) |
| Funcion | Película en una sala, con fecha, hora y precio |
| Usuario | Nombre, email, contraseña cifrada, rol y si es estudiante |
| Compra | Compra de un usuario con subtotal, descuento y total |
| Boleto | Asiento comprado (función, fila y número) |

## Requisitos

- Java 21
- PostgreSQL
- IntelliJ IDEA (u otro IDE con soporte para Gradle)

## Instalación y ejecución

1. Clonar el repositorio.

2. Crear la base de datos y el usuario en PostgreSQL:

```sql
CREATE USER admin WITH PASSWORD 'tu_contraseña';
CREATE DATABASE cine_db OWNER admin;
```

3. Copiar `.env.example` como `.env` en la raíz del proyecto y completar los valores:

```
DB_URL=jdbc:postgresql://localhost:5432/cine_db
DB_USER=admin
DB_PASSWORD=tu_contraseña
JWT_SECRET_BASE64=una_clave_en_base64_de_al_menos_32_bytes
TIME_EXPIRATION=900
CORS_ALLOWED_ORIGINS=http://localhost:5500,http://127.0.0.1:5500
```

| Variable | Descripción |
| --- | --- |
| DB_URL | Dirección de la base de datos |
| DB_USER / DB_PASSWORD | Credenciales de PostgreSQL |
| JWT_SECRET_BASE64 | Clave para firmar los tokens (mínimo 32 bytes) |
| TIME_EXPIRATION | Duración del token en segundos (máximo 3600) |
| CORS_ALLOWED_ORIGINS | Páginas autorizadas para usar la API desde el navegador |

4. Ejecutar `CineApplication`. Las tablas se crean automáticamente.

5. Abrir la documentación en `http://localhost:8081/swagger-ui.html`.

La API corre en el puerto **8081**. Se puede cambiar con `server.port` en `application.properties`.

## Crear un usuario administrador

Todos los usuarios se registran como CLIENTE. Para convertir uno en ADMIN:

```sql
UPDATE usuarios SET rol = 'ADMIN' WHERE email = 'correo@ejemplo.com';
```

Para activar el descuento de estudiante:

```sql
UPDATE usuarios SET estudiante = true WHERE email = 'correo@ejemplo.com';
```

Después de cambiar el rol hay que iniciar sesión de nuevo.

## Endpoints

Los endpoints protegidos requieren el encabezado `Authorization: Bearer <token>`.

### Autenticación

| Método | Ruta | Acceso |
| --- | --- | --- |
| POST | /api/auth/registro | Público |
| POST | /api/auth/login | Público |

### Catálogo

| Método | Ruta | Acceso |
| --- | --- | --- |
| GET | /api/generos | CLIENTE, ADMIN |
| GET | /api/generos/{id} | CLIENTE, ADMIN |
| POST | /api/generos | ADMIN |
| GET | /api/peliculas | CLIENTE, ADMIN |
| GET | /api/peliculas/{id} | CLIENTE, ADMIN |
| GET | /api/peliculas/genero/{generoId} | CLIENTE, ADMIN |
| POST | /api/peliculas | ADMIN |
| GET | /api/salas | CLIENTE, ADMIN |
| GET | /api/salas/{id} | CLIENTE, ADMIN |
| POST | /api/salas | ADMIN |
| GET | /api/funciones | CLIENTE, ADMIN |
| GET | /api/funciones/{id} | CLIENTE, ADMIN |
| GET | /api/funciones/pelicula/{peliculaId} | CLIENTE, ADMIN |
| POST | /api/funciones | ADMIN |

### Compras

| Método | Ruta | Acceso |
| --- | --- | --- |
| POST | /api/compras | CLIENTE, ADMIN |
| GET | /api/compras/mias | CLIENTE, ADMIN |
| GET | /api/compras/{id} | CLIENTE (solo las propias), ADMIN |
| GET | /api/compras | ADMIN |

## Ejemplos de uso

Registro:

```json
POST /api/auth/registro
{ "nombre": "Sebastian", "email": "sebas@cine.com", "password": "claveSegura123" }
```

Crear una función:

```json
POST /api/funciones
{ "peliculaId": 1, "salaId": 1, "fechaHora": "2026-12-20T19:30:00", "precio": 15000 }
```

Comprar boletos:

```json
POST /api/compras
{
  "boletos": [
    { "funcionId": 1, "fila": 5, "numero": 7 },
    { "funcionId": 1, "fila": 5, "numero": 8 }
  ]
}
```

## Reglas de negocio

- El cliente solo envía función, fila y asiento. El precio sale de la función y el total lo calcula el servidor.
- Un asiento no puede repetirse en la misma compra ni venderse dos veces en la misma función.
- El asiento debe existir en la sala según sus filas y asientos por fila.
- El precio de cada boleto se guarda al momento de la compra.
- Un cliente solo puede consultar sus propias compras.

## Errores

Los errores se responden en formato `ProblemDetail`:

```json
{ "status": 400, "title": "Solicitud inválida", "detail": "El asiento ya está vendido: 5-7" }
```

| Código | Significado |
| --- | --- |
| 400 | Datos inválidos o regla de negocio incumplida |
| 401 | Sin token, token vencido o credenciales incorrectas |
| 403 | El rol no tiene permiso |
| 404 | El recurso no existe |

## Frontend

El proyecto tiene un frontend en HTML, CSS y JavaScript que consume esta API. Se sirve en `http://127.0.0.1:5500` (con Live Server o `python -m http.server 5500 --bind 127.0.0.1`), y la dirección de la API se configura en `js/config.js`.

## Autor

Juan Sebastian Sierra Alarcon
