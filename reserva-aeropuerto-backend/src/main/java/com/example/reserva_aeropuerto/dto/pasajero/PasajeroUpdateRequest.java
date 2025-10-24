package com.example.reserva_aeropuerto.dto.pasajero;


import java.time.LocalDate;
import jakarta.validation.constraints.*;

public record PasajeroUpdateRequest(
        @Size(max=150) String nombreCompleto,
        LocalDate fechaNacimiento,
        @Size(max=30) String pasaporte,
        @Size(max=10) String preferenciaAsiento
) {}
