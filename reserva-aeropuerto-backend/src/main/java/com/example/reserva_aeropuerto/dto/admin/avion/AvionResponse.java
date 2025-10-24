package com.example.reserva_aeropuerto.dto.admin.avion;

public record AvionResponse(
        Long id,
        String matricula,
        String modelo,
        int capacidad,
        Long idAerolinea,
        Boolean activo
) {}