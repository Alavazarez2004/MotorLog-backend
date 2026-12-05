package com.universidad.motorlog_backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Credenciales de acceso para iniciar sesión en MotorLog")
public class AuthRequest {

    @Email(message = "El correo no es válido")
    @NotBlank(message = "El correo es obligatorio")
    @Schema(description = "Correo electrónico registrado del usuario", example = "alavazarez2004@gmail.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Schema(description = "Contraseña del usuario", example = "MiClaveSegura123!", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;
}