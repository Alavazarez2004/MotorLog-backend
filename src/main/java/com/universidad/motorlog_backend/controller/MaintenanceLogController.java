package com.universidad.motorlog_backend.controller;

import com.universidad.motorlog_backend.dto.MaintenanceLogRequest;
import com.universidad.motorlog_backend.dto.MaintenanceLogResponse;
import com.universidad.motorlog_backend.service.MaintenanceLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MaintenanceLogController {

    private final MaintenanceLogService logService;

    @PostMapping("/vehicles/{vehicleId}/logs")
    public ResponseEntity<MaintenanceLogResponse> createLog(
            @PathVariable Long vehicleId,
            @Valid @RequestBody MaintenanceLogRequest request
    ) {
        return ResponseEntity.ok(logService.createLog(vehicleId, request));
    }

    @PutMapping("/logs/{logId}")
    public ResponseEntity<MaintenanceLogResponse> updateLog(
            @PathVariable Long logId,
            @Valid @RequestBody MaintenanceLogRequest request
    ) {
        return ResponseEntity.ok(logService.updateLog(logId, request));
    }

    @PostMapping(value = "/logs/{logId}/evidences", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MaintenanceLogResponse> uploadEvidence(
            @PathVariable Long logId,
            @RequestParam("file") MultipartFile file
    ) {
        return ResponseEntity.ok(logService.uploadEvidence(logId, file));
    }

    @GetMapping("/vehicles/{vehicleId}/logs")
    public ResponseEntity<List<MaintenanceLogResponse>> getLogsByVehicle(@PathVariable Long vehicleId) {
        return ResponseEntity.ok(logService.getLogsByVehicle(vehicleId));
    }

    @GetMapping("/logs/{logId}")
    public ResponseEntity<MaintenanceLogResponse> getLogById(@PathVariable Long logId) {
        return ResponseEntity.ok(logService.getLogById(logId));
    }

    @DeleteMapping("/logs/{logId}")
    public ResponseEntity<Void> deleteLog(@PathVariable Long logId) {
        logService.deleteLog(logId);
        return ResponseEntity.noContent().build();
    }
}