package com.universidad.motorlog_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MaintenanceLogRequest {

    @NotBlank(message = "La categoría es obligatoria (PREVENTIVO, CORRECTIVO, MODIFICACION)")
    private String category;

    @NotBlank(message = "El título es obligatorio")
    private String title;

    private String description;
    private String partNumbers;   // Números de parte, marcas, proveedores
    private String wiringDetails; // Diagramas o notas de cableado eléctrico
    private Double cost;

    @NotNull(message = "La fecha del servicio es obligatoria")
    private LocalDate date;
}