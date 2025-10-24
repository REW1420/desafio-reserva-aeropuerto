package com.example.reserva_aeropuerto.dto.operacion;


import jakarta.validation.constraints.*;

public record RutaRequest(
        @NotNull Long idAerolinea,
        @NotNull Integer idOrigen,   // aeropuerto
        @NotNull Integer idDestino   // aeropuerto
) {}
