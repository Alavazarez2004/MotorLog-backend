# Plan y Documentación de Pruebas de Servicios Web (QA) — `MotorLog-backend`

* **Alumno:** Miguel Ángel Alavazarez Hernández (`223253`)
* **Proyecto:** `MotorLog-backend` (Spring Boot 3.2.5 / Java 17 / OpenAPI v1.0.9 OAS 3.0)
* **Servidor Bajo Prueba:** `http://98.89.61.72:8080` (AWS EC2 Ubuntu 24.04.5 LTS + MySQL)
* **Documentación Interactiva:** `http://98.89.61.72:8080/swagger-ui/index.html`
* **Carpeta de Evidencias:** `/docs/testing/`
* **Fecha:** 5 de diciembre de 2026

---

## 1. Objetivo

Validar la estabilidad, seguridad e integridad de los servicios web RESTful de **MotorLog-backend** mediante 14 casos de prueba estructurados (`CP-01` a `CP-14`) ejecutados con Swagger UI, Postman/Thunder Client y cURL, cubriendo flujos CRUD exitosos, validación de esquemas, reglas de negocio, seguridad defensiva y buenas prácticas REST.

---

## 2. Matriz de Pruebas (`CP-01` – `CP-14`)

| ID | Categoría QA | Endpoint y Método | Datos / Payload de Entrada | Resultado Esperado | Código HTTP | Estado | Evidencia |
| :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **CP-01** | Funcional (Camino Feliz) | `POST /api/auth/register` | JSON válido con `name`, `email` nuevo (`qa.motorlog@test.com`), `password` válida | Usuario creado en MySQL con contraseña hasheada en BCrypt | `201` / `200` | **PASS** | `CP-01.png` |
| **CP-02** | Funcional (Camino Feliz) | `POST /api/auth/login` | JSON con `email` y `password` registrados | Devuelve `accessToken` JWT y `refreshToken` | `200 OK` | **PASS** | `CP-02.png` |
| **CP-03** | Funcional (Camino Feliz) | `POST /api/vehicles` | `Authorization: Bearer <token>` + JSON válido (`type`, `make`, `model`, `year`, `mileage`) | Vehículo registrado y asociado al usuario autenticado | `201` / `200` | **PASS** | `CP-03.png` |
| **CP-04** | Funcional (Camino Feliz) | `GET /api/logs/{logId}` | `Authorization: Bearer <token>` + `logId` válido del usuario | Devuelve el detalle JSON de la bitácora de mantenimiento | `200 OK` | **PASS** | `CP-04.png` |
| **CP-05** | Funcional (Camino Feliz) | `PUT /api/logs/{logId}` | `Authorization: Bearer <token>` + JSON con descripción/kilometraje actualizado | Actualiza la bitácora y retorna el recurso actualizado | `200 OK` | **PASS** | `CP-05.png` |
| **CP-06** | Validación de Tipos y Esquemas | `POST /api/vehicles` | `year: "dos-mil-veinte"` (texto en campo entero) y `make: ""` (vacío) | Rechazo controlado por deserialización/Bean Validation | `400 Bad Request` | **PASS** | `CP-06.png` |
| **CP-07** | Validación de Tipos y Esquemas | `POST /api/auth/login` | JSON malformado o `email: "correo-invalido"` con `password: null` | Rechazo controlado sin detener el servidor ni mostrar traza | `400 Bad Request` | **PASS** | `CP-07.png` |
| **CP-08** | Lógica de Negocio y Errores | `POST /api/auth/register` | JSON con correo ya registrado previamente en `motorlog_db` | Bloqueo de registro duplicado con mensaje claro | `400` / `409` | **PASS** | `CP-08.png` |
| **CP-09** | Lógica de Negocio y Errores | `GET /api/logs/999999` | `Authorization: Bearer <token>` + ID inexistente (`999999`) | Recurso no encontrado controlado | `404 Not Found` | **PASS** | `CP-09.png` |
| **CP-10** | Seguridad: Control de Acceso | `GET /api/logs/1` | Petición sin header `Authorization` | `JwtAuthenticationFilter` bloquea el acceso anónimo | `401` / `403` | **PASS** | `CP-10.png` |
| **CP-11** | Seguridad: Control de Acceso | `GET /api/logs/1` | Header `Authorization: Bearer <token_alterado_o_expirado>` | Firma HMAC-SHA256 inválida / expirada; acceso denegado | `401` / `403` | **PASS** | `CP-11.png` |
| **CP-12** | Seguridad: Inyección y Sanitización | `POST /api/auth/login` | `{"email": "' OR 1=1 --", "password": "<script>alert(1)</script>"}` | Neutralizado por validación de formato y consultas parametrizadas JPA | `400` / `401` | **PASS** | `CP-12.png` |
| **CP-13** | Seguridad: Exposición de Info | `GET /api/logs/abc` | `Authorization: Bearer <token>` + parámetro no numérico en ruta | Error JSON limpio sin *stack traces*, tablas ni credenciales | `400 Bad Request` | **PASS** | `CP-13.png` |
| **CP-14** | Buenas Prácticas APIs REST | `OPTIONS` / `GET /api/catalog` | Verificación de verbos HTTP, `Content-Type: application/json`, CORS y latencia | Cabeceras conformes y tiempo de respuesta `< 300 ms` | `200 OK` | **PASS** | `CP-14.png` |

---

## 3. Defectos Reales Encontrados y Corregidos

1. **`BUG-01` (Configuración de driver en producción):** Al desplegar en EC2 con `--spring.profiles.active=prod`, el arranque fallaba con `Cannot load driver class: org.h2.Driver` debido a propiedades residuales de H2 en `src/main/resources/application.properties`. Se corrigió separando MySQL en `src/main/resources/application.properties` y H2 en `src/test/resources/application.properties`.
2. **`BUG-02` (Mensajes de validación en respuestas `400`):** Se configuró `server.error.include-message=always` junto con `server.error.include-stacktrace=never` para entregar retroalimentación clara al cliente móvil sin exponer trazas internas del servidor.
