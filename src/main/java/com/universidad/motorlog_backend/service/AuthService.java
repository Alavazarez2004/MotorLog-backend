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
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo ya se encuentra registrado.");
        }

        String code = emailService.generateSixDigitCode();

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .verificationCode(code)
                .codeExpiration(LocalDateTime.now().plusMinutes(10))
                .verified(false)
                .build();

        userRepository.save(user);

        System.out.println(">>> CÓDIGO DE VERIFICACIÓN PARA " + user.getEmail() + ": " + code);

        try {
            emailService.sendVerificationCode(user.getEmail(), user.getFullName(), code);
        } catch (Exception e) {
            e.printStackTrace();
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Error al enviar correo SMTP: " + e.getMessage()
            );
        }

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
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmail(request.getEmail())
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

    public AuthResponse verifyEmail(VerifyEmailRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        if (user.isVerified()) {
            String token = jwtService.generateToken(user);
            return AuthResponse.builder()
                    .token(token)
                    .refreshToken(token)
                    .fullName(user.getFullName())
                    .email(user.getEmail())
                    .build();
        }

        if (user.getVerificationCode() == null || !user.getVerificationCode().equals(request.getCode().trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El código de verificación es incorrecto.");
        }

        if (user.getCodeExpiration() != null && LocalDateTime.now().isAfter(user.getCodeExpiration())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El código ha expirado. Solicita uno nuevo.");
        }

        user.setVerified(true);
        user.setVerificationCode(null);
        user.setCodeExpiration(null);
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

    public void resendVerificationCode(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        if (user.isVerified()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Esta cuenta ya está verificada.");
        }

        String newCode = emailService.generateSixDigitCode();
        user.setVerificationCode(newCode);
        user.setCodeExpiration(LocalDateTime.now().plusMinutes(10));
        userRepository.save(user);

        emailService.sendVerificationCode(user.getEmail(), user.getFullName(), newCode);
    }
}