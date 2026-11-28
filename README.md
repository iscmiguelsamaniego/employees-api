# Nombre del Proyecto (Ej. Employees API)

Descripción breve en 2 líneas de qué resuelve el servicio y su enfoque (arquitectura limpia, seguridad, resiliencia).

## Stack Tecnológico
- Lenguaje & Framework (Java 17, Spring Boot 2.7.x)
- Base de Datos & Migraciones (MySQL 8, JPA/Hibernate)
- Documentación & Testing (Swagger/OpenAPI, JUnit 5, Mockito)
- Infraestructura & DevSecOps (Docker, variables de entorno)

## Arquitectura y Decisiones Técnicas
- Estructura por capas (Controller, Service, Repository, DTO, Exception)
- Manejo global de errores (`@RestControllerAdvice`)
- Seguridad de credenciales (`.env` en `.gitignore` + `.env.example`)

## Configuración y Ejecución Local
1. Copiar variables de entorno (`cp .env.example .env`)
2. Levantar servicios con Docker (`docker compose up -d`)
3. Arrancar aplicación (`./mvnw spring-boot:run`)

## Endpoints y Documentación
- URL de Swagger UI (`http://localhost:8080/swagger-ui.html`)
- Resumen de rutas principales (GET, POST, PUT, DELETE)

## Pruebas
- Comando para correr unit tests (`./mvnw test`)