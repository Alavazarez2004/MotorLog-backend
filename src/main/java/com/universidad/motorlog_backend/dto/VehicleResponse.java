package com.universidad.motorlog_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleResponse {
    private Long id;
    private String type;
    private String make;
    private String model;
    private Integer year;
    private Integer mileage;
    private String generation; // Opcional: solo se llena cuando type = "Carro"
    private String photoUrl;
}