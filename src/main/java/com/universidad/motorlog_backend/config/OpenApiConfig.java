package com.universidad.motorlog_backend.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "MotorLog API - Gestión de Mantenimiento Vehicular",
        version = "1.0.9",
        description = "Contrato OpenAPI 3.0 del backend de MotorLog",
        contact = @Contact(
            name = "Miguel Ángel Alavazarez Hernández",
            email = "alavazarez2004@gmail.com"
        )
    ),
    servers = {
        @Server(url = "/", description = "Servidor Actual (Automático DEV / PROD)")
    }
)
@SecurityScheme(
    name = "bearerAuth",
    description = "Autenticación mediante token JWT",
    scheme = "bearer",
    type = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
}