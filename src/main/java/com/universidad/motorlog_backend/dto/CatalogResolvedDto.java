package com.universidad.motorlog_backend.dto;

/** Nombres canónicos tal como están en el catálogo (resultado de validar un vehículo). */
public record CatalogResolvedDto(String make, String model, String generation) {
}
