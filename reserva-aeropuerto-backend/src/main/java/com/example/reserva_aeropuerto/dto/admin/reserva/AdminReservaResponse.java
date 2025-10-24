package com.example.reserva_aeropuerto.dto.admin.reserva;

public record AdminReservaResponse(
        Long id,
        String codigoVuelo,
        String salida,
        String llegada,
        String usuarioEmail,
        String pasajeroNombre,
        String asiento,
        String estado,
        Double precioTotal
) {}
