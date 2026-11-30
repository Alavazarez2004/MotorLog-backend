package com.universidad.motorlog_backend.repository;

import com.universidad.motorlog_backend.model.MaintenanceLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaintenanceLogRepository extends JpaRepository<MaintenanceLog, Long> {

    // Obtiene logs pertenecientes a un vehículo validando que sea del usuario autenticado
    List<MaintenanceLog> findByVehicleIdAndVehicleOwnerId(Long vehicleId, Long ownerId);

    Optional<MaintenanceLog> findByIdAndVehicleOwnerId(Long id, Long ownerId);
}