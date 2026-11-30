package com.universidad.motorlog_backend.controller;

import com.universidad.motorlog_backend.dto.MaintenanceLogRequest;
import com.universidad.motorlog_backend.dto.MaintenanceLogResponse;
import com.universidad.motorlog_backend.service.MaintenanceLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MaintenanceLogController {

    private final MaintenanceLogService logService;

    // Crear un registro asignado a un vehículo
    @PostMapping("/vehicles/{vehicleId}/logs")
    public ResponseEntity<MaintenanceLogResponse> createLog(
            @PathVariable Long vehicleId,
            @Valid @RequestBody MaintenanceLogRequest request
    ) {
        return ResponseEntity.ok(logService.createLog(vehicleId, request));
    }

    // Listar bitácora de un vehículo específico
    @GetMapping("/vehicles/{vehicleId}/logs")
    public ResponseEntity<List<MaintenanceLogResponse>> getLogsByVehicle(@PathVariable Long vehicleId) {
        return ResponseEntity.ok(logService.getLogsByVehicle(vehicleId));
    }

    // Obtener un registro por su ID
    @GetMapping("/logs/{logId}")
    public ResponseEntity<MaintenanceLogResponse> getLogById(@PathVariable Long logId) {
        return ResponseEntity.ok(logService.getLogById(logId));
    }

    // Eliminar un registro
    @DeleteMapping("/logs/{logId}")
    public ResponseEntity<Void> deleteLog(@PathVariable Long logId) {
        logService.deleteLog(logId);
        return ResponseEntity.noContent().build();
    }
}