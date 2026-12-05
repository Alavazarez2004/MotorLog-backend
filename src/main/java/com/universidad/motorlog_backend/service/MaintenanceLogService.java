package com.universidad.motorlog_backend.service;

import com.universidad.motorlog_backend.dto.MaintenanceLogRequest;
import com.universidad.motorlog_backend.dto.MaintenanceLogResponse;
import com.universidad.motorlog_backend.model.MaintenanceLog;
import com.universidad.motorlog_backend.model.User;
import com.universidad.motorlog_backend.model.Vehicle;
import com.universidad.motorlog_backend.repository.MaintenanceLogRepository;
import com.universidad.motorlog_backend.repository.UserRepository;
import com.universidad.motorlog_backend.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaintenanceLogService {

    private final MaintenanceLogRepository logRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
    }

    @Transactional
    public MaintenanceLogResponse createLog(Long vehicleId, MaintenanceLogRequest request) {
        User owner = getAuthenticatedUser();
        Vehicle vehicle = vehicleRepository.findByIdAndOwnerId(vehicleId, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehículo no encontrado o no autorizado"));

        if (request.getMileage() == null || request.getMileage() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El kilometraje debe ser un número positivo");
        }

        if (vehicle.getMileage() == null || request.getMileage() > vehicle.getMileage()) {
            vehicle.setMileage(request.getMileage());
            vehicleRepository.save(vehicle);
        }

        MaintenanceLog log = MaintenanceLog.builder()
                .vehicle(vehicle)
                .category(request.getCategory().trim().toUpperCase())
                .title(request.getTitle().trim())
                .mileage(request.getMileage())
                .description(request.getDescription())
                .partNumbers(request.getPartNumbers())
                .compatibility(request.getCompatibility())
                .provider(request.getProvider())
                .wiringDetails(request.getWiringDetails())
                .cost(request.getCost())
                .date(request.getDate())
                .evidenceUrls(new ArrayList<>())
                .mechanicName(request.getMechanicName() != null && !request.getMechanicName().isBlank() ? request.getMechanicName().trim() : null)
                .mechanicRating(validateRating(request.getMechanicRating()))
                .build();

        MaintenanceLog saved = logRepository.save(log);
        return mapToResponse(saved);
    }

    @Transactional
    public MaintenanceLogResponse updateLog(Long logId, MaintenanceLogRequest request) {
        User owner = getAuthenticatedUser();
        MaintenanceLog log = logRepository.findByIdAndVehicleOwnerId(logId, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado o no autorizado"));

        if (request.getMileage() == null || request.getMileage() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El kilometraje debe ser un número positivo");
        }

        Vehicle vehicle = log.getVehicle();
        if (vehicle.getMileage() == null || request.getMileage() > vehicle.getMileage()) {
            vehicle.setMileage(request.getMileage());
            vehicleRepository.save(vehicle);
        }

        log.setCategory(request.getCategory().trim().toUpperCase());
        log.setTitle(request.getTitle().trim());
        log.setMileage(request.getMileage());
        log.setDescription(request.getDescription());
        log.setPartNumbers(request.getPartNumbers());
        log.setCompatibility(request.getCompatibility());
        log.setProvider(request.getProvider());
        log.setWiringDetails(request.getWiringDetails());
        log.setCost(request.getCost());
        log.setDate(request.getDate());
        log.setMechanicName(request.getMechanicName() != null && !request.getMechanicName().isBlank() ? request.getMechanicName().trim() : null);
        log.setMechanicRating(validateRating(request.getMechanicRating()));

        if (request.getKeepEvidenceUrls() != null) {
            log.setEvidenceUrls(new ArrayList<>(request.getKeepEvidenceUrls()));
        }

        MaintenanceLog updated = logRepository.save(log);
        return mapToResponse(updated);
    }

    @Transactional
    public MaintenanceLogResponse uploadEvidence(Long logId, MultipartFile file) {
        User owner = getAuthenticatedUser();
        MaintenanceLog log = logRepository.findByIdAndVehicleOwnerId(logId, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado o no autorizado"));

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Archivo de evidencia inválido");
        }

        try {
            Path uploadDir = Paths.get("uploads/interventions");
            Files.createDirectories(uploadDir);

            String originalName = file.getOriginalFilename();
            String extension = ".jpg";
            if (originalName != null && originalName.contains(".")) {
                extension = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
            }

            String fileName = "log_" + logId + "_" + System.currentTimeMillis() + "_" + (int) (Math.random() * 1000) + extension;
            Path targetPath = uploadDir.resolve(fileName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            if (log.getEvidenceUrls() == null) {
                log.setEvidenceUrls(new ArrayList<>());
            }
            log.getEvidenceUrls().add("/uploads/interventions/" + fileName);

            MaintenanceLog saved = logRepository.save(log);
            return mapToResponse(saved);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al guardar evidencia: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<MaintenanceLogResponse> getLogsByVehicle(Long vehicleId) {
        User owner = getAuthenticatedUser();
        return logRepository.findByVehicleIdAndVehicleOwnerId(vehicleId, owner.getId())
                .stream()
                .sorted(Comparator.comparing(MaintenanceLog::getDate, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(MaintenanceLog::getId, Comparator.reverseOrder()))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MaintenanceLogResponse getLogById(Long logId) {
        User owner = getAuthenticatedUser();
        MaintenanceLog log = logRepository.findByIdAndVehicleOwnerId(logId, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado o no autorizado"));
        return mapToResponse(log);
    }

    @Transactional
    public void deleteLog(Long logId) {
        User owner = getAuthenticatedUser();
        MaintenanceLog log = logRepository.findByIdAndVehicleOwnerId(logId, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado o no autorizado"));
        logRepository.delete(log);
    }

    private MaintenanceLogResponse mapToResponse(MaintenanceLog log) {
        return MaintenanceLogResponse.builder()
                .id(log.getId())
                .vehicleId(log.getVehicle().getId())
                .category(log.getCategory())
                .title(log.getTitle())
                .mileage(log.getMileage() != null ? log.getMileage() : 0)
                .description(log.getDescription())
                .partNumbers(log.getPartNumbers())
                .compatibility(log.getCompatibility())
                .provider(log.getProvider())
                .wiringDetails(log.getWiringDetails())
                .cost(log.getCost())
                .date(log.getDate())
                .evidenceUrls(log.getEvidenceUrls() != null ? new ArrayList<>(log.getEvidenceUrls()) : List.of())
                .createdAt(log.getCreatedAt())
                .mechanicName(log.getMechanicName())
                .mechanicRating(log.getMechanicRating())
                .build();
    }

    private Integer validateRating(Integer rating) {
        if (rating == null) {
            return null;
        }
        if (rating < 1 || rating > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La calificación del mecánico debe estar entre 1 y 5 estrellas");
        }
        return rating;
    }
}