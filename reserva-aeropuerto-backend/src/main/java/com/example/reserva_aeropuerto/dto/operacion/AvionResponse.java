package com.example.reserva_aeropuerto.dto.operacion;


public record AvionResponse(
        Long id,
        String matricula,
        String modelo,
        Integer capacidad,
        Long idAerolinea,
        String aerolinea,
        boolean activo
) {}
