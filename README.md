# 🗣️ ForoHub - Challenge Alura Latam

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.3-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-8+-blue)
![JWT](https://img.shields.io/badge/JWT-Auth0-purple)
![Status](https://img.shields.io/badge/Status-Completado-success)

## 📋 Descripción

**ForoHub** es una API REST desarrollada como challenge final del programa ONE (Oracle Next Education) de Alura Latam. Replica el funcionamiento de un foro, permitiendo a los usuarios crear, listar, detallar, actualizar y eliminar tópicos de discusión, con autenticación segura mediante JWT.

---

## 🚀 Funcionalidades

- ✅ **Registrar tópico** — `POST /topicos`
- ✅ **Listar tópicos** — `GET /topicos` (paginado, ordenado por fecha ASC)
- ✅ **Detallar tópico** — `GET /topicos/{id}`
- ✅ **Actualizar tópico** — `PUT /topicos/{id}`
- ✅ **Eliminar tópico** — `DELETE /topicos/{id}`
- ✅ **Autenticación JWT** — `POST /login`

### Reglas de negocio
- Todos los campos son obligatorios al registrar un tópico.
- No se permiten tópicos duplicados (mismo título y mensaje).
- Solo usuarios autenticados pueden acceder a los endpoints de tópicos.
- El token JWT expira en 2 horas.

---

## 🛠️ Tecnologías utilizadas

| Tecnología | Versión |
|---|---|
| Java | 17 |
| Spring Boot | 3.2.3 |
| Spring Security | 6 |
| Spring Data JPA | 3 |
| Flyway Migration | 9 |
| MySQL | 8+ |
| JWT (Auth0) | 4.4.0 |
| Lombok | Latest |
| Maven | 4 |

---

## ⚙️ Configuración del entorno

### Prerrequisitos
- Java JDK 17+
- Maven 4+
- MySQL 8+

### Variables de entorno (opcionales)

| Variable | Descripción | Valor por defecto |
|---|---|---|
| `DB_USERNAME` | Usuario de MySQL | `root` |
| `DB_PASSWORD` | Contraseña de MySQL | *(vacío)* |
| `JWT_SECRET` | Clave secreta JWT | `forohub-secret-key-alura-2024` |
| `JWT_EXPIRATION` | Expiración en ms | `7200000` (2 horas) |

### application.properties
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/foro_hub?createDatabaseIfNotExist=true
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}
api.security.secret=${JWT_SECRET:forohub-secret-key-alura-2024}
api.security.expiration=${JWT_EXPIRATION:7200000}
```

### Pasos para ejecutar
```bash
# 1. Clonar el repositorio
git clone https://github.com/tu-usuario/foro-hub-alura.git

# 2. Entrar al directorio
cd foro-hub-alura

# 3. Configurar credenciales de MySQL en application.properties o variables de entorno

# 4. Ejecutar el proyecto
mvn spring-boot:run
```

La base de datos `foro_hub` se crea automáticamente. Flyway ejecuta las migraciones al iniciar.

---

## 🔐 Autenticación

### Usuario de prueba (creado automáticamente por Flyway)
```
Email:     admin@forohub.com
Contraseña: 123456
```

### Obtener token
```http
POST /login
Content-Type: application/json

{
  "email": "admin@forohub.com",
  "contrasena": "123456"
}
```
**Respuesta:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

Usar el token en todas las demás solicitudes:
```
Authorization: Bearer <token>
```

---

## 📡 Endpoints

### POST /topicos — Registrar tópico
```http
POST /topicos
Authorization: Bearer <token>
Content-Type: application/json

{
  "titulo": "Duda sobre Spring Security",
  "mensaje": "¿Cómo configuro JWT con Spring Boot 3?",
  "autor": "Juan Pérez",
  "curso": "Spring Boot"
}
```
**Respuesta:** `201 Created`

---

### GET /topicos — Listar tópicos
```http
GET /topicos
Authorization: Bearer <token>
```
Parámetros opcionales:
- `?curso=Spring Boot` — Filtrar por curso
- `?anio=2024` — Filtrar por año
- `?page=0&size=10` — Paginación

**Respuesta:** `200 OK`

---

### GET /topicos/{id} — Detallar tópico
```http
GET /topicos/1
Authorization: Bearer <token>
```
**Respuesta:** `200 OK`

---

### PUT /topicos/{id} — Actualizar tópico
```http
PUT /topicos/1
Authorization: Bearer <token>
Content-Type: application/json

{
  "titulo": "Nuevo título",
  "status": "RESUELTO"
}
```
**Respuesta:** `200 OK`

---

### DELETE /topicos/{id} — Eliminar tópico
```http
DELETE /topicos/1
Authorization: Bearer <token>
```
**Respuesta:** `204 No Content`

---

## 🗄️ Diagrama de Base de Datos

```
┌─────────────────────────────┐     ┌──────────────────────────┐
│           topicos            │     │         usuarios          │
├─────────────────────────────┤     ├──────────────────────────┤
│ id           BIGINT (PK)    │     │ id         BIGINT (PK)   │
│ titulo       VARCHAR(255)   │     │ nombre     VARCHAR(255)  │
│ mensaje      TEXT           │     │ email      VARCHAR(255)  │
│ fecha_creacion DATETIME     │     │ contrasena VARCHAR(255)  │
│ status       VARCHAR(50)    │     └──────────────────────────┘
│ autor        VARCHAR(255)   │
│ curso        VARCHAR(255)   │
└─────────────────────────────┘
```

### Status del tópico
| Valor | Descripción |
|---|---|
| `ABIERTO` | Tópico recién creado |
| `CERRADO` | Tópico cerrado |
| `RESUELTO` | Tópico con respuesta |
| `NO_RESPONDIDO` | Sin respuesta aún |

---

## 📁 Estructura del proyecto

```
src/
└── main/
    ├── java/com/alura/forohub/
    │   ├── ForoHubApplication.java
    │   ├── controller/
    │   │   ├── AutenticacionController.java
    │   │   └── TopicoController.java
    │   ├── domain/
    │   │   ├── topico/
    │   │   │   ├── Topico.java
    │   │   │   ├── StatusTopico.java
    │   │   │   ├── TopicoRepository.java
    │   │   │   ├── DatosRegistroTopico.java
    │   │   │   ├── DatosActualizarTopico.java
    │   │   │   ├── DatosRespuestaTopico.java
    │   │   │   └── DatosListadoTopico.java
    │   │   └── usuario/
    │   │       ├── Usuario.java
    │   │       ├── UsuarioRepository.java
    │   │       └── DatosAutenticacion.java
    │   └── infra/
    │       ├── exception/
    │       │   ├── TratadorDeErrores.java
    │       │   └── ValidacionException.java
    │       └── security/
    │           ├── SecurityConfigurations.java
    │           ├── SecurityFilter.java
    │           ├── TokenService.java
    │           ├── AutenticacionService.java
    │           └── DatosTokenJWT.java
    └── resources/
        ├── application.properties
        └── db/migration/
            ├── V1__create-table-topicos.sql
            ├── V2__create-table-usuarios.sql
            └── V3__insert-usuario-prueba.sql
```

---

## 👨‍💻 Autor

Desarrollado como parte del **Challenge ONE - Alura Latam** 🚀

---

## 📄 Licencia

Este proyecto está bajo la licencia MIT.

