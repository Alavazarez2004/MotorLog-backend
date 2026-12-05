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
@Schema(description = "Información del vehículo registrado en MotorLog")
public class VehicleResponse {

    @Schema(description = "ID único del vehículo", example = "1")
    private Long id;

    @Schema(description = "Tipo de vehículo", example = "Moto")
    private String type;

    @Schema(description = "Marca del vehículo", example = "Italika")
    private String make;

    @Schema(description = "Modelo del vehículo", example = "FT200")
    private String model;

    @Schema(description = "Año del vehículo", example = "2024")
    private Integer year;

    @Schema(description = "Kilometraje actual", example = "3000")
    private Integer mileage;

    @Schema(description = "Generación del vehículo (cuando es Carro)", example = "2.0T ES")
    private String generation;

    @Schema(description = "URL de la fotografía del vehículo", example = "/uploads/vehicle-1.jpg")
    private String photoUrl;
}