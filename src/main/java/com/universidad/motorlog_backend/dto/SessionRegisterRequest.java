package com.universidad.motorlog_backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionRegisterRequest {
    @NotBlank(message = "El identificador de dispositivo es obligatorio")
    private String deviceId;

    @NotBlank(message = "El nombre del dispositivo es obligatorio")
    private String deviceName;

    private String osVersion;
}