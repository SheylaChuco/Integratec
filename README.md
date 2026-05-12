# IntegraTec Backend - API REST

Este es el backend del proyecto IntegraTec, desarrollado con Spring Boot y PostgreSQL. Proporciona servicios de autenticación y gestión de usuarios para el frontend.

## 🛠️ Tecnologías Utilizadas

- **Java 21**
- **Spring Boot 4.0.6** (Spring Security, Spring Data JPA, JWT)
- **Maven** (Gestor de dependencias)
- **PostgreSQL** (Base de Datos)

## 🚀 Configuración del Proyecto Local

### 1. Requisitos Previos

Asegúrate de tener instalado:
- **JDK 21** (Versión requerida en el proyecto).
- **Maven**.
- **PostgreSQL** ejecutándose localmente.

### 2. Base de Datos

1. Crea una base de datos en PostgreSQL llamada `integratec_db`:

```sql
CREATE DATABASE integratec_db;
```

2. El proyecto usa Hibernate con `ddl-auto=update`, por lo que las tablas se crearán automáticamente al iniciar la aplicación.

### 3. Configuración de Variables de Entorno

El archivo `src/main/resources/application.properties` está configurado para usar variables de entorno. Si necesitas cambiar la configuración por defecto, puedes crear variables de entorno en tu sistema o IDE:

| Variable | Valor por Defecto | Descripción |
|----------|-------------------|-------------|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/integratec_db` | URL de la base de datos |
| `SPRING_DATASOURCE_USERNAME` | `postgres` | Usuario de PostgreSQL |
| `SPRING_DATASOURCE_PASSWORD` | `postgres123` | Contraseña de PostgreSQL |
| `JWT_SECRET` | `integratec-tecsup-secret-key-2024-sprint1` | Clave secreta para firmar JWT |
| `JWT_EXPIRATION` | `28800000` (8 horas) | Tiempo de expiración del token |

### 4. Ejecución

Desde la terminal en la raíz del proyecto:

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux/Mac
./mvnw spring-boot:run
```

El servidor se iniciará en: `http://localhost:8081`

## 📡 Endpoints Principales

### Autenticación (`/api/auth/**`)

- **POST** `/api/auth/registro`: Crea un nuevo usuario.
- **POST** `/api/auth/login`: Autentica al usuario y devuelve un **Token JWT**.

### Seguridad
- Todas las rutas fuera de `/api/auth/` están protegidas y requieren el header:
  `Authorization: Bearer <TU_TOKEN_JWT>`

## 👥 Guía para Desarrolladores

1. **Clonar el repo**: `git clone <url-del-repo>`
2. **Importar**: Abrir como proyecto Maven en IntelliJ o VS Code.
3. **Sincronizar**: Deja que Maven descargue todas las dependencias.
4. **Verificar Java**: Asegúrate de que tu IDE use el JDK 21.

---
Desarrollado para el proyecto IntegraTec.
