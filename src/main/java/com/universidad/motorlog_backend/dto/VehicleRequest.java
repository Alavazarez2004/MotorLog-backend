package com.universidad.motorlog_backend.dto;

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
public class VehicleRequest {

    @NotBlank(message = "El tipo de vehículo es obligatorio")
    private String type;

    @NotBlank(message = "La marca es obligatoria")
    private String make;

    @NotBlank(message = "El modelo es obligatorio")
    private String model;

    @NotNull(message = "El año es obligatorio")
    private Integer year;

    @NotNull(message = "El kilometraje es obligatorio")
    @Min(value = 0, message = "El kilometraje debe ser un número entero positivo")
    private Integer mileage;

    private String generation; // Opcional: solo se llena cuando type = "Carro"
}