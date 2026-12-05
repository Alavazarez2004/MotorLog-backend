package com.universidad.motorlog_backend.repository;

import com.universidad.motorlog_backend.model.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
    Optional<UserSession> findByUserIdAndDeviceId(Long userId, String deviceId);
    List<UserSession> findAllByUserIdAndActiveTrueOrderByLastActiveAtDesc(Long userId);
    Optional<UserSession> findByIdAndUserId(Long id, Long userId);
}