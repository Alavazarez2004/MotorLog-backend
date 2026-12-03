package com.universidad.motorlog_backend.service;

import com.universidad.motorlog_backend.dto.TransferResponse;
import com.universidad.motorlog_backend.dto.VehicleRequest;
import com.universidad.motorlog_backend.dto.VehicleResponse;
import com.universidad.motorlog_backend.model.CatalogType;
import com.universidad.motorlog_backend.model.User;
import com.universidad.motorlog_backend.model.Vehicle;
import com.universidad.motorlog_backend.model.VehicleTransfer;
import com.universidad.motorlog_backend.repository.UserRepository;
import com.universidad.motorlog_backend.repository.VehicleRepository;
import com.universidad.motorlog_backend.repository.VehicleTransferRepository;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final CatalogService catalogService;
    private final VehicleTransferRepository transferRepository;
    private final EmailService emailService;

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

    public VehicleResponse uploadVehiclePhoto(Long id, MultipartFile file) {
        User owner = getAuthenticatedUser();
        Vehicle vehicle = vehicleRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vehículo no encontrado o no autorizado"
                ));

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debes seleccionar una imagen válida");
        }

        try {
            Path uploadDir = Paths.get("uploads/vehicles");
            Files.createDirectories(uploadDir);

            if (vehicle.getFotoUrl() != null && vehicle.getFotoUrl().startsWith("/uploads/")) {
                Path oldFile = Paths.get(vehicle.getFotoUrl().substring(1));
                Files.deleteIfExists(oldFile);
            }

            String originalName = file.getOriginalFilename();
            String extension = ".jpg";
            if (originalName != null && originalName.contains(".")) {
                extension = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
            }

            String fileName = "vehicle_" + id + "_" + System.currentTimeMillis() + extension;
            Path targetPath = uploadDir.resolve(fileName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            vehicle.setFotoUrl("/uploads/vehicles/" + fileName);
            Vehicle saved = vehicleRepository.save(vehicle);
            return mapToResponse(saved);

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al guardar la foto del vehículo: " + e.getMessage()
            );
        }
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

    @Transactional
    public TransferResponse requestTransfer(Long vehicleId, String targetEmailRaw) {
        User seller = getAuthenticatedUser();
        Vehicle vehicle = vehicleRepository.findByIdAndOwnerId(vehicleId, seller.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehículo no encontrado o no autorizado"));

        String buyerEmail = targetEmailRaw == null ? "" : targetEmailRaw.trim().toLowerCase();
        if (buyerEmail.equalsIgnoreCase(seller.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No puedes transferir el vehículo a tu misma cuenta");
        }

        User buyer = userRepository.findByEmail(buyerEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe una cuenta con el correo " + buyerEmail));

        transferRepository.findByVehicleIdAndStatus(vehicleId, "PENDING").ifPresent(existing -> {
            existing.setStatus("CANCELLED");
            transferRepository.save(existing);
        });

        String code = emailService.generateSixDigitCode();
        String vehicleLabel = vehicle.getMake() + " " + vehicle.getModel();

        VehicleTransfer transfer = VehicleTransfer.builder()
                .vehicle(vehicle)
                .fromUser(seller)
                .toUser(buyer)
                .otpCode(code)
                .status("PENDING")
                .expiresAt(LocalDateTime.now().plusMinutes(15))
                .build();

        VehicleTransfer saved = transferRepository.save(transfer);

        emailService.sendTransferAuthorizationCode(
                seller.getEmail(),
                seller.getFullName(),
                buyer.getEmail(),
                vehicleLabel,
                code
        );

        return mapTransfer(saved);
    }

    @Transactional(readOnly = true)
    public List<TransferResponse> getIncomingPendingTransfers() {
        User current = getAuthenticatedUser();
        return transferRepository.findByToUserIdAndStatusOrderByCreatedAtDesc(current.getId(), "PENDING")
                .stream()
                .map(this::mapTransfer)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TransferResponse> getOutgoingPendingTransfers() {
        User current = getAuthenticatedUser();
        return transferRepository.findByFromUserIdAndStatusOrderByCreatedAtDesc(current.getId(), "PENDING")
                .stream()
                .map(this::mapTransfer)
                .toList();
    }

    @Transactional
    public void acceptTransfer(Long transferId, String codeRaw) {
        User buyer = getAuthenticatedUser();
        VehicleTransfer transfer = transferRepository.findById(transferId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitud no encontrada"));

        if (!transfer.getToUser().getId().equals(buyer.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No estás autorizado para aceptar esta transferencia");
        }
        if (!"PENDING".equals(transfer.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Esta solicitud ya no está vigente");
        }
        if (transfer.getExpiresAt().isBefore(LocalDateTime.now())) {
            transfer.setStatus("CANCELLED");
            transferRepository.save(transfer);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El código expiró. Pide al vendedor iniciar de nuevo");
        }

        String code = codeRaw == null ? "" : codeRaw.trim();
        if (!transfer.getOtpCode().equals(code)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Código incorrecto. Verifica con el vendedor");
        }

        Vehicle vehicle = transfer.getVehicle();
        vehicle.setOwner(buyer);
        vehicleRepository.save(vehicle);

        transfer.setStatus("ACCEPTED");
        transferRepository.save(transfer);
    }

    @Transactional
    public void cancelTransfer(Long transferId) {
        User seller = getAuthenticatedUser();
        VehicleTransfer transfer = transferRepository.findById(transferId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitud no encontrada"));

        if (!transfer.getFromUser().getId().equals(seller.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo el propietario actual puede cancelar la solicitud");
        }
        transfer.setStatus("CANCELLED");
        transferRepository.save(transfer);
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
                .photoUrl(vehicle.getFotoUrl())
                .build();
    }

    private TransferResponse mapTransfer(VehicleTransfer t) {
        Vehicle v = t.getVehicle();
        return TransferResponse.builder()
                .id(t.getId())
                .vehicleId(v.getId())
                .vehicleLabel(v.getMake() + " " + v.getModel())
                .vehicleYear(v.getYear())
                .fromUserName(t.getFromUser().getFullName())
                .fromUserEmail(t.getFromUser().getEmail())
                .toUserEmail(t.getToUser().getEmail())
                .status(t.getStatus())
                .build();
    }
}