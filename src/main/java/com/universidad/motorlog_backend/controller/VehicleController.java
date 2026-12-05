package com.universidad.motorlog_backend.controller;

import com.universidad.motorlog_backend.dto.TransferResponse;
import com.universidad.motorlog_backend.dto.VehicleRequest;
import com.universidad.motorlog_backend.dto.VehicleResponse;
import com.universidad.motorlog_backend.service.VehicleService;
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
import java.util.Map;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
@Tag(name = "Vehículos y Transferencias", description = "Gestión de vehículos, fotografías y transferencia de propiedad entre usuarios")
@SecurityRequirement(name = "bearerAuth")
public class VehicleController {

    private final VehicleService vehicleService;

    @Operation(summary = "Registrar vehículo", description = "Crea un nuevo vehículo o motocicleta asociado al usuario autenticado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Vehículo creado", content = @Content(schema = @Schema(implementation = VehicleResponse.class))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    @PostMapping
    public ResponseEntity<VehicleResponse> createVehicle(@Valid @RequestBody VehicleRequest request) {
        return ResponseEntity.ok(vehicleService.createVehicle(request));
    }

    @Operation(summary = "Actualizar vehículo", description = "Actualiza los datos de un vehículo existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Vehículo actualizado", content = @Content(schema = @Schema(implementation = VehicleResponse.class))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "404", description = "Vehículo no encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<VehicleResponse> updateVehicle(
            @PathVariable Long id,
            @Valid @RequestBody VehicleRequest request) {
        return ResponseEntity.ok(vehicleService.updateVehicle(id, request));
    }

    @Operation(summary = "Subir foto de vehículo", description = "Sube una fotografía principal para el vehículo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Foto actualizada", content = @Content(schema = @Schema(implementation = VehicleResponse.class))),
        @ApiResponse(responseCode = "404", description = "Vehículo no encontrado")
    })
    @PostMapping(value = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VehicleResponse> uploadVehiclePhoto(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(vehicleService.uploadVehiclePhoto(id, file));
    }

    @Operation(summary = "Listar mis vehículos", description = "Devuelve los vehículos registrados por el usuario actual")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Vehículos obtenidos")
    })
    @GetMapping
    public ResponseEntity<List<VehicleResponse>> getMyVehicles() {
        return ResponseEntity.ok(vehicleService.getMyVehicles());
    }

    @Operation(summary = "Obtener vehículo por ID", description = "Consulta los detalles de un vehículo específico")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Vehículo encontrado", content = @Content(schema = @Schema(implementation = VehicleResponse.class))),
        @ApiResponse(responseCode = "404", description = "Vehículo no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> getVehicleById(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleService.getVehicleById(id));
    }

    @Operation(summary = "Eliminar vehículo", description = "Elimina un vehículo registrado por su ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Vehículo eliminado"),
        @ApiResponse(responseCode = "404", description = "Vehículo no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(@PathVariable Long id) {
        vehicleService.deleteVehicle(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Solicitar transferencia de vehículo", description = "Inicia la transferencia de un vehículo hacia el correo del usuario destino")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Solicitud de transferencia creada", content = @Content(schema = @Schema(implementation = TransferResponse.class))),
        @ApiResponse(responseCode = "404", description = "Vehículo o usuario destino no encontrado")
    })
    @PostMapping("/{id}/transfer/request")
    public ResponseEntity<TransferResponse> requestTransfer(
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        return ResponseEntity.ok(vehicleService.requestTransfer(id, body.get("email")));
    }

    @Operation(summary = "Listar transferencias entrantes", description = "Obtiene las transferencias pendientes de aceptación para el usuario actual")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Transferencias entrantes obtenidas")
    })
    @GetMapping("/transfers/incoming")
    public ResponseEntity<List<TransferResponse>> getIncomingTransfers() {
        return ResponseEntity.ok(vehicleService.getIncomingPendingTransfers());
    }

    @Operation(summary = "Listar transferencias salientes", description = "Obtiene las transferencias enviadas por el usuario actual")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Transferencias salientes obtenidas")
    })
    @GetMapping("/transfers/outgoing")
    public ResponseEntity<List<TransferResponse>> getOutgoingTransfers() {
        return ResponseEntity.ok(vehicleService.getOutgoingPendingTransfers());
    }

    @Operation(summary = "Aceptar transferencia", description = "Confirma la recepción del vehículo mediante el código de transferencia")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Vehículo recibido correctamente"),
        @ApiResponse(responseCode = "400", description = "Código de transferencia inválido"),
        @ApiResponse(responseCode = "404", description = "Transferencia no encontrada")
    })
    @PostMapping("/transfers/{transferId}/accept")
    public Map<String, String> acceptTransfer(
            @PathVariable Long transferId,
            @RequestBody Map<String, String> body
    ) {
        vehicleService.acceptTransfer(transferId, body.get("code"));
        return Map.of("message", "Vehículo recibido correctamente");
    }

    @Operation(summary = "Cancelar transferencia", description = "Cancela una transferencia pendiente por su ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Transferencia cancelada"),
        @ApiResponse(responseCode = "404", description = "Transferencia no encontrada")
    })
    @DeleteMapping("/transfers/{transferId}")
    public ResponseEntity<Void> cancelTransfer(@PathVariable Long transferId) {
        vehicleService.cancelTransfer(transferId);
        return ResponseEntity.noContent().build();
    }
}