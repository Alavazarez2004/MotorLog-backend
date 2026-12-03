package com.universidad.motorlog_backend.controller;

import com.universidad.motorlog_backend.dto.SessionRegisterRequest;
import com.universidad.motorlog_backend.dto.SessionResponse;
import com.universidad.motorlog_backend.service.UserSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final UserSessionService sessionService;

    @PostMapping("/register")
    public ResponseEntity<SessionResponse> register(@Valid @RequestBody SessionRegisterRequest request) {
        return ResponseEntity.ok(sessionService.registerOrUpdateSession(request));
    }

    @GetMapping
    public ResponseEntity<List<SessionResponse>> list(
            @RequestParam(name = "currentDeviceId", required = false) String currentDeviceId
    ) {
        return ResponseEntity.ok(sessionService.getActiveSessions(currentDeviceId));
    }

    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Void> revoke(@PathVariable Long sessionId) {
        sessionService.revokeSession(sessionId);
        return ResponseEntity.noContent().build();
    }
}