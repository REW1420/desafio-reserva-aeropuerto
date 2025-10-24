package com.example.reserva_aeropuerto.dto.admin.vuelo;

import jakarta.validation.constraints.NotBlank;

public record VueloEstadoRequest(
        @NotBlank String estado
) {}
