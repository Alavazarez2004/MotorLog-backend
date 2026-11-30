package com.universidad.motorlog_backend.service;

import com.universidad.motorlog_backend.dto.VehicleRequest;
import com.universidad.motorlog_backend.dto.VehicleResponse;
import com.universidad.motorlog_backend.model.CatalogType;
import com.universidad.motorlog_backend.model.User;
import com.universidad.motorlog_backend.model.Vehicle;
import com.universidad.motorlog_backend.repository.UserRepository;
import com.universidad.motorlog_backend.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final CatalogService catalogService;

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Usuario autenticado no encontrado"
                ));
    }

    public VehicleResponse createVehicle(VehicleRequest request) {
        User owner = getAuthenticatedUser();

        if (request.getMileage() == null || request.getMileage() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El kilometraje solo acepta números enteros positivos"
            );
        }

        // Valida tipo, marca, modelo, generación y año contra tu catálogo propio
        CatalogType catalogType = CatalogType.parse(request.getType());
        CatalogService.Resolved resolved = catalogService.validate(
                catalogType,
                request.getMake(),
                request.getModel(),
                request.getGeneration(),
                request.getYear()
        );

        Vehicle vehicle = Vehicle.builder()
                .owner(owner)
                .type(catalogType.name())
                .make(resolved.make())
                .model(resolved.model())
                .generation(resolved.generation())
                .year(request.getYear())
                .mileage(request.getMileage())
                .build();

        Vehicle saved = vehicleRepository.save(vehicle);
        return mapToResponse(saved);
    }

    public List<VehicleResponse> getMyVehicles() {
        User owner = getAuthenticatedUser();
        return vehicleRepository.findByOwnerId(owner.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public VehicleResponse getVehicleById(Long id) {
        User owner = getAuthenticatedUser();
        Vehicle vehicle = vehicleRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vehículo no encontrado o no autorizado"
                ));
        return mapToResponse(vehicle);
    }

    public VehicleResponse updateVehicle(Long id, VehicleRequest request) {
        User owner = getAuthenticatedUser();
        Vehicle vehicle = vehicleRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vehículo no encontrado o no autorizado"
                ));

        int currentMileage = vehicle.getMileage() != null ? vehicle.getMileage() : 0;

        if (request.getMileage() == null || request.getMileage() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El kilometraje solo acepta números enteros positivos"
            );
        }

        if (request.getMileage() < currentMileage) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El nuevo kilometraje (" + request.getMileage() + " km) no puede ser menor al registrado (" + currentMileage + " km)"
            );
        }

        // Valida también los datos actualizados contra el catálogo
        CatalogType catalogType = CatalogType.parse(request.getType());
        CatalogService.Resolved resolved = catalogService.validate(
                catalogType,
                request.getMake(),
                request.getModel(),
                null,
                request.getYear()
        );

        vehicle.setType(catalogType.name());
        vehicle.setMake(resolved.make());
        vehicle.setModel(resolved.model());
        vehicle.setGeneration(resolved.generation());
        vehicle.setYear(request.getYear());
        vehicle.setMileage(request.getMileage());

        Vehicle updated = vehicleRepository.save(vehicle);
        return mapToResponse(updated);
    }

    public void deleteVehicle(Long id) {
        User owner = getAuthenticatedUser();
        Vehicle vehicle = vehicleRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vehículo no encontrado o no autorizado"
                ));
        vehicleRepository.delete(vehicle);
    }

    private VehicleResponse mapToResponse(Vehicle vehicle) {
        return VehicleResponse.builder()
                .id(vehicle.getId())
                .type(vehicle.getType())
                .make(vehicle.getMake())
                .model(vehicle.getModel())
                .generation(vehicle.getGeneration())
                .year(vehicle.getYear())
                .mileage(vehicle.getMileage() != null ? vehicle.getMileage() : 0)
                .build();
    }
}