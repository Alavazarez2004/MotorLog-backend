package com.universidad.motorlog_backend.repository;

import com.universidad.motorlog_backend.model.VehicleTransfer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VehicleTransferRepository extends JpaRepository<VehicleTransfer, Long> {
    List<VehicleTransfer> findByToUserIdAndStatusOrderByCreatedAtDesc(Long toUserId, String status);
    List<VehicleTransfer> findByFromUserIdAndStatusOrderByCreatedAtDesc(Long fromUserId, String status);
    Optional<VehicleTransfer> findByVehicleIdAndStatus(Long vehicleId, String status);
}