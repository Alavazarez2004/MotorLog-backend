package com.universidad.motorlog_backend.repository;

import com.universidad.motorlog_backend.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByOwnerId(Long userId);
    Optional<Vehicle> findByIdAndOwnerId(Long id, Long userId);
}