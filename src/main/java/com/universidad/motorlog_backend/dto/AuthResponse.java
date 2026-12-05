package com.universidad.motorlog_backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta de autenticación con tokens JWT y datos del usuario")
public class AuthResponse {

    @Schema(description = "Token JWT de acceso (Bearer)", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String token;

    @Schema(description = "Token para refrescar la sesión", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String refreshToken;

    @Schema(description = "Nombre completo del usuario", example = "Miguel Ángel Alavazarez Hernández")
    private String fullName;

    @Schema(description = "Correo electrónico del usuario", example = "alavazarez2004@gmail.com")
    private String email;
}