package com.universidad.motorlog_backend.controller;

import com.universidad.motorlog_backend.dto.SessionRegisterRequest;
import com.universidad.motorlog_backend.dto.SessionResponse;
import com.universidad.motorlog_backend.service.UserSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
@Tag(name = "Sesiones de Dispositivo", description = "Registro, consulta y revocación de sesiones activas del usuario")
@SecurityRequirement(name = "bearerAuth")
public class SessionController {

    private final UserSessionService sessionService;

    @Operation(summary = "Registrar o actualizar sesión", description = "Registra un dispositivo o actualiza su actividad reciente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sesión registrada", content = @Content(schema = @Schema(implementation = SessionResponse.class))),
        @ApiResponse(responseCode = "400", description = "Datos de sesión inválidos")
    })
    @PostMapping("/register")
    public ResponseEntity<SessionResponse> register(@Valid @RequestBody SessionRegisterRequest request) {
        return ResponseEntity.ok(sessionService.registerOrUpdateSession(request));
    }

    @Operation(summary = "Listar sesiones activas", description = "Obtiene las sesiones registradas para el usuario autenticado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sesiones obtenidas")
    })
    @GetMapping
    public ResponseEntity<List<SessionResponse>> list(
            @RequestParam(name = "currentDeviceId", required = false) String currentDeviceId
    ) {
        return ResponseEntity.ok(sessionService.getActiveSessions(currentDeviceId));
    }

    @Operation(summary = "Revocar sesión", description = "Cierra o revoca una sesión activa por su ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Sesión revocada"),
        @ApiResponse(responseCode = "404", description = "Sesión no encontrada")
    })
    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Void> revoke(@PathVariable Long sessionId) {
        sessionService.revokeSession(sessionId);
        return ResponseEntity.noContent().build();
    }
}