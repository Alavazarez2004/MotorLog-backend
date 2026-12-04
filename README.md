# MotorLog — API REST Backend

Servidor backend desarrollado en **Java 17** y **Spring Boot 3.2.5** con persistencia en **MySQL 8**, encargado de gestionar la autenticación stateless con **JWT**, el catálogo vehicular propio (`catalog-seed.json`), el garaje, las intervenciones con evidencias fotográficas, las sesiones multi-dispositivo y las transferencias de propiedad mediante código OTP.

---

## Características Principales

* **Seguridad Stateless con JWT:** Registro e inicio de sesión con contraseñas cifradas mediante **BCrypt** y tokens firmados con **HMAC-SHA256**.
* **Catálogo Vehicular Integrado (`catalog-seed.json`):** Inicialización automática e idempotente de marcas, modelos, rangos de años y generaciones para automóviles y motocicletas sin depender de APIs externas.
* **Gestión de Garaje y Bitácora:** Endpoints REST protegidos por propietario para vehículos e intervenciones (`PREVENTIVO`, `CORRECTIVO`, `MODIFICACION`), actualización automática de odómetro y calificación de mano de obra (1 a 5 estrellas).
* **Almacenamiento de Evidencias:** Carga multiparte (`MultipartFile`) de fotografías de vehículos e intervenciones servidas como recursos estáticos desde `/uploads/**`.
* **Traspaso Vehicular y Recuperación por OTP:** Envío transaccional de códigos de 6 dígitos vía **SMTP (Gmail)** para restablecimiento de contraseña y confirmación de transferencia de vehículos.
* **Control de Sesiones Activas:** Registro y revocación de dispositivos móviles vinculados por usuario.

---

## Stack Tecnológico

| Componente | Tecnología / Versión |
| :--- | :--- |
| **Lenguaje** | Java OpenJDK 17 |
| **Framework** | Spring Boot `3.2.5` (Web, Security, Data JPA, Validation, Mail) |
| **Base de Datos** | MySQL `8.0.x` |
| **Autenticación** | JJWT (JSON Web Token) + BCrypt |
| **Construcción** | Apache Maven (`mvnw`) |
| **Despliegue** | Ubuntu Server 24.04 LTS en AWS EC2 (`systemd`) |

---

## Estructura del Proyecto

```text
src/main/
├── java/com/universidad/motorlog_backend/
│   ├── config/          # SecurityConfig, JwtService, JwtAuthenticationFilter, WebConfig
│   ├── controller/      # Auth, Vehicle, MaintenanceLog, Catalog, Transfer, Session
│   ├── dto/             # Objetos de transferencia validados con Jakarta Validation
│   ├── model/           # User, Vehicle, MaintenanceLog, VehicleCatalog, VehicleTransfer, UserSession
│   ├── repository/      # Interfaces Spring Data JPA
│   └── service/         # Lógica de negocio, EmailService y CatalogSeeder
└── resources/
    ├── application.properties
    └── catalog-seed.json
```

---

## Instalación y Ejecución Local

1. Clonar el repositorio y seleccionar la etiqueta de entrega:
   ```bash
   git clone https://github.com/Alavazarez2004/MotorLog-backend.git
   cd MotorLog-backend
   git checkout v1.0.10
   ```
2. Crear la base de datos en **MySQL 8**:
   ```sql
   CREATE DATABASE IF NOT EXISTS motorlog_db
     CHARACTER SET utf8mb4
     COLLATE utf8mb4_unicode_ci;
   ```
3. Configurar las credenciales de base de datos, clave secreta JWT y correo SMTP en variables de entorno o en `src/main/resources/application.properties` (sin subir contraseñas reales al repositorio).
4. Compilar y ejecutar el servidor:
   ```bash
   ./mvnw clean package -DskipTests
   java -jar target/motorlog_backend-0.0.1-SNAPSHOT.jar
   ```
5. Verificar funcionamiento:
   ```bash
   curl -i http://localhost:8080/catalog/motorcycle/makes
   ```

---

## Endpoints Principales

| Método | Ruta | Acceso | Descripción |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` · `/login` | Público | Registro e inicio de sesión (retorna JWT). |
| `POST` | `/api/auth/forgot-password` · `/reset-password` | Público | Recuperación de contraseña con código OTP. |
| `GET` | `/catalog/{type}/makes` | Público | Consulta de marcas, modelos y años (`catalog-seed.json`). |
| `GET/POST/PUT/DEL` | `/api/vehicles` | JWT | Gestión de vehículos del usuario autenticado. |
| `POST` | `/api/vehicles/{id}/photo` | JWT | Subida de fotografía del vehículo. |
| `GET/POST/PUT/DEL` | `/api/vehicles/{id}/logs` · `/api/logs/{id}` | JWT | CRUD de intervenciones en bitácora. |
| `POST` | `/api/logs/{logId}/evidences` | JWT | Subida de evidencias fotográficas de intervención. |
| `POST/GET/DEL` | `/api/vehicles/{id}/transfer/...` | JWT | Solicitud, autorización OTP y cancelación de traspaso. |
| `POST/GET/DEL` | `/api/sessions` | JWT | Registro y consulta de dispositivos activos. |

---

## Autoría

* **Desarrollador:** Miguel Ángel Alavazarez Hernández (Matrícula: `223253`)
* **Institución:** Universidad Politécnica de Chiapas — Ingeniería en Software
* **Asignatura:** Aplicaciones Web Orientadas A Servicios
