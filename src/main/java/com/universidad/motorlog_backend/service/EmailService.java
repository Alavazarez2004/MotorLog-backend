package com.universidad.motorlog_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public String generateSixDigitCode() {
        SecureRandom random = new SecureRandom();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }

    public void sendVerificationCode(String toEmail, String userName, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("MotorLog - Tu código de verificación: " + code);
        message.setText(
            "Hola " + userName + ",\n\n" +
            "Tu código de verificación para MotorLog es:\n\n" +
            "    " + code + "\n\n" +
            "Este código expira en 10 minutos. Si no solicitaste este correo, puedes ignorarlo."
        );
        mailSender.send(message);
    }

    public void sendTransferAuthorizationCode(
            String sellerEmail,
            String sellerName,
            String buyerEmail,
            String vehicleLabel,
            String code
    ) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(sellerEmail);
        message.setSubject("MotorLog - Código de autorización para transferir " + vehicleLabel + ": " + code);
        message.setText(
            "Hola " + sellerName + ",\n\n" +
            "Has iniciado la transferencia de tu vehículo " + vehicleLabel + " hacia la cuenta " + buyerEmail + ".\n\n" +
            "Entrega este código de 6 dígitos al comprador ÚNICAMENTE cuando desees confirmar el traspaso:\n\n" +
            "    " + code + "\n\n" +
            "El código expira en 15 minutos. Si no iniciaste esta transferencia, ignora este mensaje."
        );
        mailSender.send(message);
    }
}