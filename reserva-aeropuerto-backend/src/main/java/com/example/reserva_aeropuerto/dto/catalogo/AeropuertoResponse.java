package com.example.reserva_aeropuerto.dto.catalogo;


public record AeropuertoResponse(
        Integer id,
        String iata,
        String nombre,
        Integer idCiudad,
        String ciudad,
        Integer idPais,
        String pais
) {}
