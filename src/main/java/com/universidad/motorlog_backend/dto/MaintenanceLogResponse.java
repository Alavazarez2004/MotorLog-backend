package com.universidad.motorlog_backend.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MaintenanceLogResponse {

    private Long id;
    private Long vehicleId;
    private String category;
    private String title;
    private String description;
    private String partNumbers;
    private String wiringDetails;
    private Double cost;
    private LocalDate date;
    private LocalDateTime createdAt;
}