package com.example.reserva_aeropuerto.dto.admin.ruta;

public record RutaResponse(
        Integer id,
        Long idAerolinea,
        Integer idOrigen,
        Integer idDestino
) {}