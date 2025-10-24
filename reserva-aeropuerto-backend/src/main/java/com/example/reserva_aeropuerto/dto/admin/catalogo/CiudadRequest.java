package com.example.reserva_aeropuerto.dto.admin.catalogo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CiudadRequest(
        @NotBlank String nombre,
        @NotNull Integer idPais
) {}
