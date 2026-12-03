package com.universidad.motorlog_backend.service;

import com.universidad.motorlog_backend.dto.SessionRegisterRequest;
import com.universidad.motorlog_backend.dto.SessionResponse;
import com.universidad.motorlog_backend.model.User;
import com.universidad.motorlog_backend.model.UserSession;
import com.universidad.motorlog_backend.repository.UserRepository;
import com.universidad.motorlog_backend.repository.UserSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserSessionService {

    private final UserSessionRepository sessionRepository;
    private final UserRepository userRepository;

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
    }

    @Transactional
    public SessionResponse registerOrUpdateSession(SessionRegisterRequest request) {
        User user = getAuthenticatedUser();
        String cleanDeviceId = request.getDeviceId().trim();
        String cleanName = request.getDeviceName().trim();
        String cleanOs = request.getOsVersion() != null ? request.getOsVersion().trim() : null;

        UserSession session = sessionRepository.findByUserIdAndDeviceId(user.getId(), cleanDeviceId)
                .map(existing -> {
                    existing.setDeviceName(cleanName);
                    existing.setOsVersion(cleanOs);
                    existing.setActive(true);
                    existing.setLastActiveAt(LocalDateTime.now());
                    return existing;
                })
                .orElseGet(() -> UserSession.builder()
                        .user(user)
                        .deviceId(cleanDeviceId)
                        .deviceName(cleanName)
                        .osVersion(cleanOs)
                        .lastActiveAt(LocalDateTime.now())
                        .active(true)
                        .build());

        UserSession saved = sessionRepository.save(session);
        return toResponse(saved, cleanDeviceId);
    }

    @Transactional(readOnly = true)
    public List<SessionResponse> getActiveSessions(String currentDeviceId) {
        User user = getAuthenticatedUser();
        String activeId = currentDeviceId != null ? currentDeviceId.trim() : "";
        return sessionRepository.findAllByUserIdAndActiveTrueOrderByLastActiveAtDesc(user.getId())
                .stream()
                .map(s -> toResponse(s, activeId))
                .toList();
    }

    @Transactional
    public void revokeSession(Long sessionId) {
        User user = getAuthenticatedUser();
        UserSession session = sessionRepository.findByIdAndUserId(sessionId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sesión no encontrada"));
        session.setActive(false);
        sessionRepository.save(session);
    }

    private SessionResponse toResponse(UserSession s, String currentDeviceId) {
        return SessionResponse.builder()
                .id(s.getId())
                .deviceId(s.getDeviceId())
                .deviceName(s.getDeviceName())
                .osVersion(s.getOsVersion())
                .lastActiveAt(s.getLastActiveAt())
                .currentDevice(!currentDeviceId.isBlank() && currentDeviceId.equals(s.getDeviceId()))
                .build();
    }
}