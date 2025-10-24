package com.example.reserva_aeropuerto.dto.admin.ruta;

import jakarta.validation.constraints.NotNull;


public record RutaUpdateRequest(
        @NotNull Long idAerolinea,
        @NotNull Integer idOrigen,
        @NotNull Integer idDestino
) {}