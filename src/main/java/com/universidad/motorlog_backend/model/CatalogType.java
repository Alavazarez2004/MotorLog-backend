package com.universidad.motorlog_backend.model;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

public enum CatalogType {
    CAR, MOTORCYCLE;

    /** Acepta CAR / car / carro(s) y MOTORCYCLE / moto(s). */
    public static CatalogType parse(String raw) {
        String s = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
        return switch (s) {
            case "car", "cars", "carro", "carros" -> CAR;
            case "motorcycle", "motorcycles", "moto", "motos" -> MOTORCYCLE;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Tipo inválido. Usa CAR o MOTORCYCLE");
        };
    }
}
