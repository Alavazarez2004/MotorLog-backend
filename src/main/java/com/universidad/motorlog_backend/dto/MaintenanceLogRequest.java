package com.universidad.motorlog_backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Datos de entrada para crear o editar una bitácora de mantenimiento")
public class MaintenanceLogRequest {

    @NotBlank(message = "La categoría es obligatoria (PREVENTIVO, CORRECTIVO, MODIFICACION)")
    @Schema(description = "Categoría del mantenimiento", example = "PREVENTIVO", allowableValues = {"PREVENTIVO", "CORRECTIVO", "MODIFICACION"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String category;

    @NotBlank(message = "El título es obligatorio")
    @Size(min = 3, max = 120, message = "El título debe tener entre 3 y 120 caracteres")
    @Schema(description = "Título breve del servicio realizado", example = "Cambio de aceite sintético y filtro", requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;

    @NotNull(message = "El kilometraje es obligatorio")
    @Min(value = 0, message = "El kilometraje no puede ser negativo")
    @Schema(description = "Kilometraje del vehículo al realizar el servicio", example = "3250", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer mileage;

    @Schema(description = "Descripción detallada del trabajo", example = "Se reemplazó aceite 10W-40 y filtro original")
    private String description;

    @Schema(description = "Números de parte de las refacciones", example = "CASTROL-10W40, FIL-200")
    private String partNumbers;

    @Schema(description = "Compatibilidad de las piezas", example = "Italika FT200 2020-2026")
    private String compatibility;

    @Schema(description = "Proveedor o refaccionaria", example = "Refaccionaria MotoPartes Tuxtla")
    private String provider;

    @Schema(description = "Detalles de cableado o conexiones eléctricas", example = "Relevador conectado a ignición +12V")
    private String wiringDetails;

    @Min(value = 0, message = "El costo no puede ser negativo")
    @Schema(description = "Costo total del servicio en MXN", example = "850.00")
    private Double cost;

    @Schema(description = "Nombre del taller o mecánico", example = "Taller Central")
    private String mechanicName;

    @Min(value = 1, message = "La calificación mínima es 1")
    @Max(value = 5, message = "La calificación máxima es 5")
    @Schema(description = "Calificación del servicio (1 a 5)", example = "5")
    private Integer mechanicRating;

    @NotNull(message = "La fecha del servicio es obligatoria")
    @Schema(description = "Fecha en que se realizó el servicio", example = "2026-12-04", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate date;

    @Schema(description = "URLs de evidencias fotográficas que se conservan al editar")
    private List<String> keepEvidenceUrls;
}