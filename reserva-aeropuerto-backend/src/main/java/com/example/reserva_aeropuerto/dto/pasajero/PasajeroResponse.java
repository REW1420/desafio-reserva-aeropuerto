package com.example.reserva_aeropuerto.dto.pasajero;


import java.time.LocalDate;

public record PasajeroResponse(
        Long id,
        String nombreCompleto,
        LocalDate fechaNacimiento,
        String pasaporte,
        String preferenciaAsiento
) {}
