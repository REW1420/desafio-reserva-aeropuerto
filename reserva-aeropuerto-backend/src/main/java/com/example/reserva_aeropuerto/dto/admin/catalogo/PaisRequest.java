package com.example.reserva_aeropuerto.dto.admin.catalogo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PaisRequest(
        @NotBlank String nombre,
        @NotBlank @Size(min = 2, max = 2) String codigoIso2
) {}
