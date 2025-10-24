// AeropuertoResponse.java
package com.example.reserva_aeropuerto.dto.admin.aeropuerto;

public record AeropuertoResponse(
        Integer id,
        String iata,
        String nombre,
        Integer idCiudad
) {}
