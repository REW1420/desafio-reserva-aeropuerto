package com.example.reserva_aeropuerto.dto.admin.aerolinea;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AerolineaUpdateRequest(
        @NotBlank String nombre,
        Integer idPais,
        @NotNull Boolean activo
) {}