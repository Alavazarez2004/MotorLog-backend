package com.universidad.motorlog_backend.controller;

import com.universidad.motorlog_backend.dto.MaintenanceLogRequest;
import com.universidad.motorlog_backend.dto.MaintenanceLogResponse;
import com.universidad.motorlog_backend.service.MaintenanceLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Bitácoras de Mantenimiento", description = "Registro, consulta, edición, eliminación y carga de evidencias de mantenimiento")
@SecurityRequirement(name = "bearerAuth")
public class MaintenanceLogController {

    private final MaintenanceLogService logService;

    @Operation(summary = "Crear bitácora de mantenimiento", description = "Registra un nuevo mantenimiento para un vehículo específico")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Bitácora creada", content = @Content(schema = @Schema(implementation = MaintenanceLogResponse.class))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "404", description = "Vehículo no encontrado")
    })
    @PostMapping("/vehicles/{vehicleId}/logs")
    public ResponseEntity<MaintenanceLogResponse> createLog(
            @PathVariable Long vehicleId,
            @Valid @RequestBody MaintenanceLogRequest request
    ) {
        return ResponseEntity.ok(logService.createLog(vehicleId, request));
    }

    @Operation(summary = "Actualizar bitácora", description = "Modifica una bitácora de mantenimiento existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Bitácora actualizada", content = @Content(schema = @Schema(implementation = MaintenanceLogResponse.class))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "404", description = "Bitácora no encontrada")
    })
    @PutMapping("/logs/{logId}")
    public ResponseEntity<MaintenanceLogResponse> updateLog(
            @PathVariable Long logId,
            @Valid @RequestBody MaintenanceLogRequest request
    ) {
        return ResponseEntity.ok(logService.updateLog(logId, request));
    }

    @Operation(summary = "Subir evidencia de mantenimiento", description = "Adjunta una imagen de evidencia a una bitácora")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Evidencia cargada", content = @Content(schema = @Schema(implementation = MaintenanceLogResponse.class))),
        @ApiResponse(responseCode = "400", description = "Archivo no válido"),
        @ApiResponse(responseCode = "404", description = "Bitácora no encontrada")
    })
    @PostMapping(value = "/logs/{logId}/evidences", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MaintenanceLogResponse> uploadEvidence(
            @PathVariable Long logId,
            @RequestParam("file") MultipartFile file
    ) {
        return ResponseEntity.ok(logService.uploadEvidence(logId, file));
    }

    @Operation(summary = "Listar bitácoras por vehículo", description = "Obtiene el historial de mantenimientos de un vehículo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Historial obtenido"),
        @ApiResponse(responseCode = "404", description = "Vehículo no encontrado")
    })
    @GetMapping("/vehicles/{vehicleId}/logs")
    public ResponseEntity<List<MaintenanceLogResponse>> getLogsByVehicle(@PathVariable Long vehicleId) {
        return ResponseEntity.ok(logService.getLogsByVehicle(vehicleId));
    }

    @Operation(summary = "Obtener bitácora por ID", description = "Consulta el detalle de una bitácora específica")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Bitácora encontrada", content = @Content(schema = @Schema(implementation = MaintenanceLogResponse.class))),
        @ApiResponse(responseCode = "404", description = "Bitácora no encontrada")
    })
    @GetMapping("/logs/{logId}")
    public ResponseEntity<MaintenanceLogResponse> getLogById(@PathVariable Long logId) {
        return ResponseEntity.ok(logService.getLogById(logId));
    }

    @Operation(summary = "Eliminar bitácora", description = "Elimina una bitácora de mantenimiento por su ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Bitácora eliminada"),
        @ApiResponse(responseCode = "404", description = "Bitácora no encontrada")
    })
    @DeleteMapping("/logs/{logId}")
    public ResponseEntity<Void> deleteLog(@PathVariable Long logId) {
        logService.deleteLog(logId);
        return ResponseEntity.noContent().build();
    }
}