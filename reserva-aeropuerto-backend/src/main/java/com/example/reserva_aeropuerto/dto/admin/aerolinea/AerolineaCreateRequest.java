package com.example.reserva_aeropuerto.dto.admin.aerolinea;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AerolineaCreateRequest(
        @NotBlank String nombre,
        Integer idPais,                 // puede ser null (FK nullable)
        @NotNull Boolean activo
) {
}
