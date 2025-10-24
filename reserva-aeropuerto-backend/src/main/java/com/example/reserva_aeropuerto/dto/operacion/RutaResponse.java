package com.example.reserva_aeropuerto.dto.operacion;


public record RutaResponse(
        Integer id,
        Long idAerolinea,
        String aerolinea,
        Integer idOrigen,
        String origenIata,
        Integer idDestino,
        String destinoIata
) {}
