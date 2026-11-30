package com.universidad.motorlog_backend.service;

import com.universidad.motorlog_backend.dto.MaintenanceLogRequest;
import com.universidad.motorlog_backend.dto.MaintenanceLogResponse;
import com.universidad.motorlog_backend.model.MaintenanceLog;
import com.universidad.motorlog_backend.model.User;
import com.universidad.motorlog_backend.model.Vehicle;
import com.universidad.motorlog_backend.repository.MaintenanceLogRepository;
import com.universidad.motorlog_backend.repository.UserRepository;
import com.universidad.motorlog_backend.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaintenanceLogService {

    private final MaintenanceLogRepository logRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    public MaintenanceLogResponse createLog(Long vehicleId, MaintenanceLogRequest request) {
        User owner = getAuthenticatedUser();
        Vehicle vehicle = vehicleRepository.findByIdAndOwnerId(vehicleId, owner.getId())
                .orElseThrow(() -> new RuntimeException("Vehículo no encontrado o no pertenece al usuario"));

        MaintenanceLog log = MaintenanceLog.builder()
                .vehicle(vehicle)
                .category(request.getCategory())
                .title(request.getTitle())
                .description(request.getDescription())
                .partNumbers(request.getPartNumbers())
                .wiringDetails(request.getWiringDetails())
                .cost(request.getCost())
                .date(request.getDate())
                .build();

        MaintenanceLog saved = logRepository.save(log);
        return mapToResponse(saved);
    }

    public List<MaintenanceLogResponse> getLogsByVehicle(Long vehicleId) {
        User owner = getAuthenticatedUser();
        return logRepository.findByVehicleIdAndVehicleOwnerId(vehicleId, owner.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public MaintenanceLogResponse getLogById(Long logId) {
        User owner = getAuthenticatedUser();
        MaintenanceLog log = logRepository.findByIdAndVehicleOwnerId(logId, owner.getId())
                .orElseThrow(() -> new RuntimeException("Registro no encontrado o no autorizado"));
        return mapToResponse(log);
    }

    public void deleteLog(Long logId) {
        User owner = getAuthenticatedUser();
        MaintenanceLog log = logRepository.findByIdAndVehicleOwnerId(logId, owner.getId())
                .orElseThrow(() -> new RuntimeException("Registro no encontrado o no autorizado"));
        logRepository.delete(log);
    }

    private MaintenanceLogResponse mapToResponse(MaintenanceLog log) {
        return MaintenanceLogResponse.builder()
                .id(log.getId())
                .vehicleId(log.getVehicle().getId())
                .category(log.getCategory())
                .title(log.getTitle())
                .description(log.getDescription())
                .partNumbers(log.getPartNumbers())
                .wiringDetails(log.getWiringDetails())
                .cost(log.getCost())
                .date(log.getDate())
                .createdAt(log.getCreatedAt())
                .build();
    }
}