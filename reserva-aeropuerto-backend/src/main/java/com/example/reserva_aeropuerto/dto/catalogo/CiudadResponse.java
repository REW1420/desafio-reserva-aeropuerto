package com.example.reserva_aeropuerto.dto.catalogo;

public record CiudadResponse(
        Integer id,
        String nombre,
        Integer idPais,
        String pais
) {}