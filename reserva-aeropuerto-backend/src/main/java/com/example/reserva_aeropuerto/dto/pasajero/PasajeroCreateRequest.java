package com.example.reserva_aeropuerto.dto.pasajero;


import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record PasajeroCreateRequest(
        @NotBlank @Size(max=150) String nombreCompleto,
        @NotNull LocalDate fechaNacimiento,
        @NotBlank @Size(max=30) String pasaporte,
        @Size(max=10) String preferenciaAsiento
) {}
