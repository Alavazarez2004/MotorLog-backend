package com.universidad.motorlog_backend.controller;

import com.universidad.motorlog_backend.dto.AuthRequest;
import com.universidad.motorlog_backend.dto.AuthResponse;
import com.universidad.motorlog_backend.dto.RegisterRequest;
import com.universidad.motorlog_backend.dto.VerifyEmailRequest;
import com.universidad.motorlog_backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Registro de usuarios, inicio de sesión JWT, verificación de correo y recuperación de contraseña")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Registrar usuario", description = "Crea una cuenta nueva y envía el código de verificación al correo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario registrado", content = @Content(schema = @Schema(implementation = AuthResponse.class))),
        @ApiResponse(responseCode = "400", description = "Datos de registro inválidos"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @Operation(summary = "Iniciar sesión", description = "Autentica al usuario con correo y contraseña y devuelve tokens JWT")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Inicio de sesión exitoso", content = @Content(schema = @Schema(implementation = AuthResponse.class))),
        @ApiResponse(responseCode = "400", description = "Credenciales inválidas o correo no verificado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @Operation(summary = "Verificar correo electrónico", description = "Valida el código enviado al correo para activar la cuenta")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Correo verificado correctamente", content = @Content(schema = @Schema(implementation = AuthResponse.class))),
        @ApiResponse(responseCode = "400", description = "Código inválido o expirado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/verify-email")
    public ResponseEntity<AuthResponse> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        return ResponseEntity.ok(authService.verifyEmail(request));
    }

    @Operation(summary = "Reenviar código de verificación", description = "Envía un nuevo código de verificación al correo indicado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Código enviado correctamente"),
        @ApiResponse(responseCode = "400", description = "Correo no válido o no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/resend-code")
    public Map<String, String> resendCode(@RequestBody Map<String, String> body) {
        authService.resendVerificationCode(body.get("email"));
        return Map.of("message", "Código enviado correctamente");
    }

    @Operation(summary = "Solicitar recuperación de contraseña", description = "Envía un código para restablecer la contraseña al correo del usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Código enviado a tu correo"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/forgot-password")
    public Map<String, String> forgotPassword(@RequestBody Map<String, String> body) {
        try {
            authService.sendPasswordResetCode(body.get("email"));
            return Map.of("message", "Código enviado a tu correo");
        } catch (org.springframework.web.server.ResponseStatusException e) {
            return Map.of("error", e.getReason() != null ? e.getReason() : "Error en solicitud");
        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("error", "Error interno: " + e.getMessage());
        }
    }

    @Operation(summary = "Restablecer contraseña", description = "Actualiza la contraseña utilizando el código de recuperación enviado al correo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Contraseña actualizada correctamente"),
        @ApiResponse(responseCode = "400", description = "Código inválido o datos incorrectos"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/reset-password")
    public Map<String, String> resetPassword(@RequestBody Map<String, String> body) {
        try {
            authService.resetPassword(
                    body.get("email"),
                    body.get("code"),
                    body.get("newPassword")
            );
            return Map.of("message", "Contraseña actualizada correctamente");
        } catch (org.springframework.web.server.ResponseStatusException e) {
            return Map.of("error", e.getReason() != null ? e.getReason() : "Error al restablecer");
        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("error", "Error interno: " + e.getMessage());
        }
    }
}