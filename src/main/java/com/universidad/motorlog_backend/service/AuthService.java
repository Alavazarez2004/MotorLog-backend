package com.universidad.motorlog_backend.service;

import com.universidad.motorlog_backend.config.JwtService;
import com.universidad.motorlog_backend.dto.AuthRequest;
import com.universidad.motorlog_backend.dto.AuthResponse;
import com.universidad.motorlog_backend.dto.RegisterRequest;
import com.universidad.motorlog_backend.dto.VerifyEmailRequest;
import com.universidad.motorlog_backend.model.User;
import com.universidad.motorlog_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String cleanEmail = request.getEmail().trim().toLowerCase();
        String cleanName = request.getFullName().trim();

        if (!cleanName.matches("^[a-zA-Z]+( [a-zA-Z]+)*$")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El nombre no puede tener números, símbolos, tildes ni dobles espacios."
            );
        }

        if (userRepository.existsByEmail(cleanEmail)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo ya se encuentra registrado.");
        }

        User user = User.builder()
                .fullName(cleanName)
                .email(cleanEmail)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .verified(true)
                .build();

        userRepository.save(user);

        String jwtToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateToken(user);

        return AuthResponse.builder()
                .token(jwtToken)
                .refreshToken(refreshToken)
                .fullName(user.getFullName())
                .email(user.getEmail())
                .build();
    }

    public AuthResponse login(AuthRequest request) {
        String cleanEmail = request.getEmail().trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        cleanEmail,
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmail(cleanEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        String jwtToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateToken(user);

        return AuthResponse.builder()
                .token(jwtToken)
                .refreshToken(refreshToken)
                .fullName(user.getFullName())
                .email(user.getEmail())
                .build();
    }

    @Transactional
    public void sendPasswordResetCode(String rawEmail) {
        if (rawEmail == null || rawEmail.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa un correo válido.");
        }

        String cleanEmail = rawEmail.trim().toLowerCase();
        User user = userRepository.findByEmail(cleanEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe una cuenta con ese correo."));

        String code = emailService.generateSixDigitCode();
        user.setResetCode(code);
        user.setResetCodeExpiry(LocalDateTime.now().plusMinutes(15));
        userRepository.save(user);

        System.out.println(">>> CÓDIGO DE RECUPERACIÓN PARA " + cleanEmail + ": " + code);

        try {
            emailService.sendVerificationCode(user.getEmail(), user.getFullName(), code);
        } catch (Exception e) {
            e.printStackTrace();
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo enviar el correo de recuperación: " + e.getMessage()
            );
        }
    }

    @Transactional
    public void resetPassword(String rawEmail, String rawCode, String newPassword) {
        String cleanEmail = rawEmail != null ? rawEmail.trim().toLowerCase() : "";
        String cleanCode = rawCode != null ? rawCode.trim() : "";

        if (newPassword == null || newPassword.length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña debe tener al menos 6 caracteres.");
        }

        User user = userRepository.findByEmail(cleanEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));

        if (user.getResetCode() == null ||
                !user.getResetCode().equals(cleanCode) ||
                user.getResetCodeExpiry() == null ||
                user.getResetCodeExpiry().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El código es inválido o ha expirado.");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setResetCode(null);
        user.setResetCodeExpiry(null);
        userRepository.save(user);
    }

    public AuthResponse verifyEmail(VerifyEmailRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        String token = jwtService.generateToken(user);
        return AuthResponse.builder()
                .token(token)
                .refreshToken(token)
                .fullName(user.getFullName())
                .email(user.getEmail())
                .build();
    }

    public void resendVerificationCode(String email) {
        sendPasswordResetCode(email);
    }
}