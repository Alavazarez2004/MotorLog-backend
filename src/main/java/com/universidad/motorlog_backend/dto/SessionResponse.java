package com.universidad.motorlog_backend.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionResponse {
    private Long id;
    private String deviceId;
    private String deviceName;
    private String osVersion;
    private LocalDateTime lastActiveAt;
    private boolean currentDevice;
}