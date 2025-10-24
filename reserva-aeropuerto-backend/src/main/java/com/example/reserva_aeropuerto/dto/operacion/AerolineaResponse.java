package com.example.reserva_aeropuerto.dto.operacion;


public record AerolineaResponse(
        Long id,
        String nombre,
        Integer idPais,
        String pais,
        boolean activo
) {}
