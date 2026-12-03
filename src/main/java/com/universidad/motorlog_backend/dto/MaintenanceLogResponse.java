package com.universidad.motorlog_backend.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MaintenanceLogResponse {

    private Long id;
    private Long vehicleId;
    private String category;
    private String title;
    private Integer mileage;
    private String description;
    private String partNumbers;
    private String compatibility;
    private String provider;
    private String wiringDetails;
    private Double cost;
    private String mechanicName;
    private Integer mechanicRating;
    private LocalDate date;
    private List<String> evidenceUrls;
    private LocalDateTime createdAt;
}