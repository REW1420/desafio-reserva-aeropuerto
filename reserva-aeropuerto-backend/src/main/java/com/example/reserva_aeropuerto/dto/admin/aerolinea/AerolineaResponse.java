package com.example.reserva_aeropuerto.dto.admin.aerolinea;

public record AerolineaResponse(
        Long id,
        String nombre,
        Integer idPais,
        Boolean activo
) {
}
