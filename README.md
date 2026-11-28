# INVEX Employees API

Microservicio RESTful para la administración integral y búsqueda de registros de empleados, construido con enfoque en arquitectura en capas limpia, integridad de datos, manejo centralizado de excepciones y prácticas DevSecOps.

## Stack Tecnológico

* **Lenguaje & Framework:** Java 17, Spring Boot 2.7.18 (Spring Web, Spring Data JPA, Bean Validation)
* **Base de Datos & Migraciones:** MySQL 8.0, Hibernate (`ddl-auto=validate`), Liquibase (migraciones versionadas en XML), H2 (entorno de pruebas)
* **Documentación:** Springdoc OpenAPI 3 / Swagger UI (`v1.0.0`)
* **Testing:** JUnit 5, Mockito, Spring MockMvc
* **Infraestructura & DevSecOps:** Docker, Docker Compose, gestión externa de secretos mediante `.env`

## Arquitectura y Decisiones Técnicas

* **Arquitectura por Capas Desacoplada:**
  * `controller`: Exposición de contratos REST, validación de entrada (`@Valid`, `@Validated`) y documentación OpenAPI.
  * `service` / `service.impl`: Lógica de negocio transaccional (`@Transactional`), inserción en lote (`saveAll`), actualización parcial segura sin sobrescritura de nulos y búsqueda dinámica mediante `ExampleMatcher`.
  * `repository`: Persistencia desacoplada sobre `JpaRepository`.
  * `dto`: Contratos inmutables implementados con `record` de Java 17 (`EmployeeCreateRequest`, `EmployeeUpdateRequest`, `EmployeeResponse`, `ErrorResponse`).
  * `exception`: Manejo global de errores (`@RestControllerAdvice` + `ErrorController`) con respuestas JSON estandarizadas (`400`, `404`, `405`, `500`) y página Whitelabel deshabilitada.
* **Control de Esquema con Liquibase:** El esquema relacional se gestiona mediante changelogs declarativos (`db.changelog-master.xml`), mientras Hibernate opera en modo `validate` para garantizar consistencia estricta entre entidad y base de datos.
* **Seguridad de Credenciales (DevSecOps):** Cero credenciales hardcodeadas en el código fuente. Las variables sensibles se cargan de forma nativa desde `.env` (excluido en `.gitignore`) con plantilla documentada en `.env.example`.

## Configuración y Ejecución Local

### Prerrequisitos
* JDK 17+
* Docker y Docker Compose
* Maven 3.8+ (o Maven Wrapper incluido `./mvnw`)

### Pasos de arranque
1. **Clonar el repositorio y configurar variables de entorno:**
   ```bash
   cp .env.example .env
   ```
   *(Ajusta los valores de `DB_URL`, `DB_USER`, `DB_PASSWORD` y `APP_PORT` en `.env` según tu entorno local).*

2. **Levantar la base de datos MySQL con Docker:**
   ```bash
   docker compose up -d
   ```

3. **Ejecutar la aplicación:**
   ```bash
   ./mvnw spring-boot:run
   ```
   Al iniciar, Liquibase aplicará automáticamente las migraciones y el servicio quedará disponible en `http://localhost:8080`.

## Endpoints y Documentación

* **Swagger UI:** `http://localhost:8080/swagger-ui/index.html` (alias: `http://localhost:8080/swagger-ui.html`)
* **Especificación OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

| Método | Ruta | Descripción | Códigos HTTP |
| :--- | :--- | :--- | :--- |
| `GET` | `/employees` | Devuelve el listado completo de empleados registrados. | `200` |
| `GET` | `/employees/{id}` | Recupera el detalle de un empleado por su ID. | `200`, `404` |
| `POST` | `/employees` | Inserta uno o varios empleados en una misma petición (arreglo JSON). | `201`, `400` |
| `PUT` | `/employees/{id}` | Actualiza total o parcialmente los campos de un empleado existente. | `200`, `400`, `404` |
| `DELETE` | `/employees/{id}` | Elimina un empleado por su ID. | `204`, `404` |
| `GET` | `/employees/search?name={name}` | Busca empleados por coincidencia parcial (case-insensitive) en cualquier campo de nombre. | `200` |

## Evidencia de Pruebas de Endpoints (`curl`)

### 1. Registrar un empleado (`POST /employees`)
**Request:**
```bash
curl -i -X POST http://localhost:8080/employees \
  -H "Content-Type: application/json" \
  -d '[
    {
      "firstName": "Juan",
      "middleName": "Carlos",
      "lastName": "Pérez",
      "secondLastName": "López",
      "age": 30,
      "gender": "Masculino",
      "birthDate": "15-05-1996",
      "position": "Java Backend Developer",
      "active": true
    }
  ]'
```
**Response (`201 Created`):**
```json
[
  {
    "id": 1,
    "firstName": "Juan",
    "middleName": "Carlos",
    "lastName": "Pérez",
    "secondLastName": "López",
    "age": 30,
    "gender": "Masculino",
    "birthDate": "15-05-1996",
    "position": "Java Backend Developer",
    "createdAt": "27-11-2026 23:30:53",
    "active": true
  }
]
```

### 2. Registrar múltiples empleados en una petición (`POST /employees`)
**Request:**
```bash
curl -i -X POST http://localhost:8080/employees \
  -H "Content-Type: application/json" \
  -d '[
    {
      "firstName": "María",
      "middleName": "Fernanda",
      "lastName": "Gómez",
      "secondLastName": "Ruiz",
      "age": 28,
      "gender": "Femenino",
      "birthDate": "22-08-1998",
      "position": "QA Automation Engineer",
      "active": true
    },
    {
      "firstName": "Roberto",
      "middleName": null,
      "lastName": "Méndez",
      "secondLastName": "Soto",
      "age": 35,
      "gender": "Masculino",
      "birthDate": "10-11-1991",
      "position": "Tech Lead",
      "active": true
    }
  ]'
```
**Response (`201 Created`):**
```json
[
  {
    "id": 2,
    "firstName": "María",
    "middleName": "Fernanda",
    "lastName": "Gómez",
    "secondLastName": "Ruiz",
    "age": 28,
    "gender": "Femenino",
    "birthDate": "22-08-1998",
    "position": "QA Automation Engineer",
    "createdAt": "27-11-2026 23:31:10",
    "active": true
  },
  {
    "id": 3,
    "firstName": "Roberto",
    "middleName": null,
    "lastName": "Méndez",
    "secondLastName": "Soto",
    "age": 35,
    "gender": "Masculino",
    "birthDate": "10-11-1991",
    "position": "Tech Lead",
    "createdAt": "27-11-2026 23:31:10",
    "active": true
  }
]
```

### 3. Listar todos los empleados (`GET /employees`)
**Request:**
```bash
curl -i -X GET http://localhost:8080/employees
```
**Response (`200 OK`):**
```json
[
  {
    "id": 1,
    "firstName": "Juan",
    "middleName": "Carlos",
    "lastName": "Pérez",
    "secondLastName": "López",
    "age": 30,
    "gender": "Masculino",
    "birthDate": "15-05-1996",
    "position": "Java Backend Developer",
    "createdAt": "27-11-2026 23:30:54",
    "active": true
  },
  {
    "id": 2,
    "firstName": "María",
    "middleName": "Fernanda",
    "lastName": "Gómez",
    "secondLastName": "Ruiz",
    "age": 28,
    "gender": "Femenino",
    "birthDate": "22-08-1998",
    "position": "QA Automation Engineer",
    "createdAt": "27-11-2026 23:31:10",
    "active": true
  },
  {
    "id": 3,
    "firstName": "Roberto",
    "middleName": null,
    "lastName": "Méndez",
    "secondLastName": "Soto",
    "age": 35,
    "gender": "Masculino",
    "birthDate": "10-11-1991",
    "position": "Tech Lead",
    "createdAt": "27-11-2026 23:31:10",
    "active": true
  }
]
```

### 4. Obtener detalle por ID (`GET /employees/{id}`)
**Request:**
```bash
curl -i -X GET http://localhost:8080/employees/1
```
**Response (`200 OK`):**
```json
{
  "id": 1,
  "firstName": "Juan",
  "middleName": "Carlos",
  "lastName": "Pérez",
  "secondLastName": "López",
  "age": 30,
  "gender": "Masculino",
  "birthDate": "15-05-1996",
  "position": "Java Backend Developer",
  "createdAt": "27-11-2026 23:30:54",
  "active": true
}
```

### 5. Búsqueda parcial por nombre (`GET /employees/search?name={name}`)
**Request:**
```bash
curl -i -X GET "http://localhost:8080/employees/search?name=mar"
```
**Response (`200 OK`):**
```json
[
  {
    "id": 2,
    "firstName": "María",
    "middleName": "Fernanda",
    "lastName": "Gómez",
    "secondLastName": "Ruiz",
    "age": 28,
    "gender": "Femenino",
    "birthDate": "22-08-1998",
    "position": "QA Automation Engineer",
    "createdAt": "27-11-2026 23:31:10",
    "active": true
  }
]
```

### 6. Actualización parcial (`PUT /employees/{id}`)
**Request:**
```bash
curl -i -X PUT http://localhost:8080/employees/1 \
  -H "Content-Type: application/json" \
  -d '{
    "position": "Senior Java Backend Developer",
    "age": 31
  }'
```
**Response (`200 OK`):**
```json
{
  "id": 1,
  "firstName": "Juan",
  "middleName": "Carlos",
  "lastName": "Pérez",
  "secondLastName": "López",
  "age": 31,
  "gender": "Masculino",
  "birthDate": "15-05-1996",
  "position": "Senior Java Backend Developer",
  "createdAt": "27-11-2026 23:30:54",
  "active": true
}
```

### 7. Eliminar empleado (`DELETE /employees/{id}`)
**Request:**
```bash
curl -i -X DELETE http://localhost:8080/employees/2
```
**Response:**
```http
HTTP/1.1 204 No Content
```

### 8. Manejo de Errores (`400 Bad Request` y `404 Not Found`)
**Validación fallida (`400 Bad Request`):**
```bash
curl -i -X POST http://localhost:8080/employees \
  -H "Content-Type: application/json" \
  -d '[{"firstName": "", "lastName": "Test", "age": 15, "gender": "M", "birthDate": "01-01-2011", "position": "Intern"}]'
```
```json
{
  "timestamp": "2026-11-28T05:31:58.899018791Z",
  "status": 400,
  "error": "Bad Request",
  "message": "createEmployees.requests[0].age: La edad mínima es 18 años"
}
```

**Recurso inexistente (`404 Not Found`):**
```bash
curl -i -X GET http://localhost:8080/employees/9999
```
```json
{
  "timestamp": "2026-11-28T05:31:58.916261143Z",
  "status": 404,
  "error": "Not Found",
  "message": "Empleado no encontrado con id: 9999"
}
```

## Pruebas Automatizadas

Para ejecutar la suite completa de pruebas unitarias y de capa web (JUnit 5 + Mockito + MockMvc):

```bash
./mvnw test
```

### Resultado de Ejecución
<img width="1197" height="813" alt="Resultado de pruebas unitarias y MockMvc" src="https://github.com/user-attachments/assets/8bc66c82-f590-4443-993a-321f9b4d9ade" />
