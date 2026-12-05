package com.universidad.motorlog_backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Detalle completo de una bitácora de mantenimiento registrada")
public class MaintenanceLogResponse {

    @Schema(description = "ID único de la bitácora", example = "10")
    private Long id;

    @Schema(description = "ID del vehículo asociado", example = "1")
    private Long vehicleId;

    @Schema(description = "Categoría del mantenimiento", example = "PREVENTIVO")
    private String category;

    @Schema(description = "Título del mantenimiento", example = "Cambio de aceite sintético y filtro")
    private String title;

    @Schema(description = "Kilometraje registrado", example = "3250")
    private Integer mileage;

    @Schema(description = "Descripción del trabajo realizado", example = "Se reemplazó aceite 10W-40")
    private String description;

    @Schema(description = "Números de parte utilizados", example = "CASTROL-10W40")
    private String partNumbers;

    @Schema(description = "Compatibilidad de piezas", example = "Italika FT200")
    private String compatibility;

    @Schema(description = "Proveedor", example = "Refaccionaria MotoPartes")
    private String provider;

    @Schema(description = "Detalles de cableado", example = "Cableado directo con fusible 15A")
    private String wiringDetails;

    @Schema(description = "Costo total en MXN", example = "850.00")
    private Double cost;

    @Schema(description = "Nombre del mecánico", example = "Taller Central")
    private String mechanicName;

    @Schema(description = "Calificación del mecánico (1-5)", example = "5")
    private Integer mechanicRating;

    @Schema(description = "Fecha del mantenimiento", example = "2026-12-04")
    private LocalDate date;

    @Schema(description = "Lista de URLs de imágenes de evidencia")
    private List<String> evidenceUrls;

    @Schema(description = "Fecha y hora de creación del registro", example = "2026-12-04T20:10:00")
    private LocalDateTime createdAt;
}