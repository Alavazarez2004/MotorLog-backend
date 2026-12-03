package com.universidad.motorlog_backend.controller;

import com.universidad.motorlog_backend.dto.TransferResponse;
import com.universidad.motorlog_backend.dto.VehicleRequest;
import com.universidad.motorlog_backend.dto.VehicleResponse;
import com.universidad.motorlog_backend.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @PostMapping
    public ResponseEntity<VehicleResponse> createVehicle(@Valid @RequestBody VehicleRequest request) {
        return ResponseEntity.ok(vehicleService.createVehicle(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleResponse> updateVehicle(
            @PathVariable Long id,
            @Valid @RequestBody VehicleRequest request) {
        return ResponseEntity.ok(vehicleService.updateVehicle(id, request));
    }

    @PostMapping(value = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VehicleResponse> uploadVehiclePhoto(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(vehicleService.uploadVehiclePhoto(id, file));
    }

    @GetMapping
    public ResponseEntity<List<VehicleResponse>> getMyVehicles() {
        return ResponseEntity.ok(vehicleService.getMyVehicles());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> getVehicleById(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleService.getVehicleById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(@PathVariable Long id) {
        vehicleService.deleteVehicle(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/transfer/request")
    public ResponseEntity<TransferResponse> requestTransfer(
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        return ResponseEntity.ok(vehicleService.requestTransfer(id, body.get("email")));
    }

    @GetMapping("/transfers/incoming")
    public ResponseEntity<List<TransferResponse>> getIncomingTransfers() {
        return ResponseEntity.ok(vehicleService.getIncomingPendingTransfers());
    }

    @GetMapping("/transfers/outgoing")
    public ResponseEntity<List<TransferResponse>> getOutgoingTransfers() {
        return ResponseEntity.ok(vehicleService.getOutgoingPendingTransfers());
    }

    @PostMapping("/transfers/{transferId}/accept")
    public ResponseEntity<ResponseEntity<Map<String,String>>> acceptTransfer(
            @PathVariable Long transferId,
            @RequestBody Map<String, String> body
    ) {
        vehicleService.acceptTransfer(transferId, body.get("code"));
        return ResponseEntity.ok(ResponseEntity.ok(Map.of("message", "Vehículo recibido correctamente")));
    }

    @DeleteMapping("/transfers/{transferId}")
    public ResponseEntity<Void> cancelTransfer(@PathVariable Long transferId) {
        vehicleService.cancelTransfer(transferId);
        return ResponseEntity.noContent().build();
    }
}