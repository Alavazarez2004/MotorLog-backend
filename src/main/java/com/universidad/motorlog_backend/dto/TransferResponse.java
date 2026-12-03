package com.universidad.motorlog_backend.dto;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransferResponse {
    private Long id;
    private Long vehicleId;
    private String vehicleLabel;
    private Integer vehicleYear;
    private String fromUserName;
    private String fromUserEmail;
    private String toUserEmail;
    private String status;
}