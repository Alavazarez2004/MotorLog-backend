package com.universidad.motorlog_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MaintenanceLogRequest {

    @NotBlank(message = "La categoría es obligatoria (PREVENTIVO, CORRECTIVO, MODIFICACION)")
    private String category;

    @NotBlank(message = "El título es obligatorio")
    private String title;

    @NotNull(message = "El kilometraje es obligatorio")
    private Integer mileage;

    private String description;
    private String partNumbers;
    private String compatibility;
    private String provider;
    private String wiringDetails;
    private Double cost;
    private String mechanicName;
    private Integer mechanicRating;

    @NotNull(message = "La fecha del servicio es obligatoria")
    private LocalDate date;

    // Opcional al editar: conserva solo las URLs de evidencias que el usuario no eliminó
    private List<String> keepEvidenceUrls;
}