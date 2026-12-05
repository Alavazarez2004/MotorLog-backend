package com.universidad.motorlog_backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Información de una solicitud o historial de transferencia de vehículo")
public class TransferResponse {

    @Schema(description = "ID único de la transferencia", example = "7")
    private Long id;

    @Schema(description = "ID del vehículo transferido", example = "1")
    private Long vehicleId;

    @Schema(description = "Etiqueta descriptiva del vehículo", example = "Italika FT200")
    private String vehicleLabel;

    @Schema(description = "Año del vehículo", example = "2024")
    private Integer vehicleYear;

    @Schema(description = "Nombre del propietario que envía", example = "Miguel Ángel Alavazarez Hernández")
    private String fromUserName;

    @Schema(description = "Correo del propietario que envía", example = "alavazarez2004@gmail.com")
    private String fromUserEmail;

    @Schema(description = "Correo del destinatario que recibe", example = "receptor@ejemplo.com")
    private String toUserEmail;

    @Schema(description = "Estado actual de la transferencia", example = "PENDING", allowableValues = {"PENDING", "ACCEPTED", "CANCELLED"})
    private String status;
}