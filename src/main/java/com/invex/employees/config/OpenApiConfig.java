package com.invex.employees.config;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "INVEX Employees API",
                version = "1.0.0",
                description = "Servicio RESTful para administración y búsqueda de empleados",
                contact = @Contact(name = "Miguel Ángel Samaniego")
        )
)
public class OpenApiConfig {
}