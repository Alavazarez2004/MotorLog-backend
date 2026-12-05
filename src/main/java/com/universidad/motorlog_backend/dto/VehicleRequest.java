package com.universidad.motorlog_backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Datos de entrada para registrar o actualizar un vehículo")
public class VehicleRequest {

    @NotBlank(message = "El tipo de vehículo es obligatorio")
    @Schema(description = "Tipo de vehículo", example = "Moto", allowableValues = {"Moto", "Carro"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;

    @NotBlank(message = "La marca es obligatoria")
    @Schema(description = "Marca del fabricante", example = "Italika", requiredMode = Schema.RequiredMode.REQUIRED)
    private String make;

    @NotBlank(message = "El modelo es obligatorio")
    @Schema(description = "Modelo del vehículo", example = "FT200", requiredMode = Schema.RequiredMode.REQUIRED)
    private String model;

    @NotNull(message = "El año es obligatorio")
    @Min(value = 1950, message = "El año debe ser válido")
    @Schema(description = "Año del vehículo", example = "2024", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer year;

    @NotNull(message = "El kilometraje es obligatorio")
    @Min(value = 0, message = "El kilometraje debe ser un número entero positivo")
    @Schema(description = "Kilometraje actual", example = "3000", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer mileage;

    @Schema(description = "Generación del vehículo (solo aplica cuando type = Carro)", example = "2.0T ES", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String generation;
}