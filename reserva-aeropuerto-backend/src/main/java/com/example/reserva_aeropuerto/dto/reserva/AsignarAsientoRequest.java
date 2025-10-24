package com.example.reserva_aeropuerto.dto.reserva;


import jakarta.validation.constraints.*;

public record AsignarAsientoRequest(
        @NotBlank @Size(max=5) String asiento
) {}
