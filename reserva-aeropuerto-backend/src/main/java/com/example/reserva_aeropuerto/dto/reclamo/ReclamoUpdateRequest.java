package com.example.reserva_aeropuerto.dto.reclamo;

public record ReclamoUpdateRequest(
        String descripcion,
        String estado   // ABIERTO / EN_PROCESO / CERRADO
) {}
