package com.example.reserva_aeropuerto.dto.reclamo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AerolineaCreateRequest(
        @NotBlank String nombre,
        Integer idPais,                 // puede ser null (FK nullable)
        @NotNull Boolean activo
) {
}
