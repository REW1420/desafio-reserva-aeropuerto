package com.example.reserva_aeropuerto.dto.auth;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank @Size(min=2, max=120) String nombre,
        @NotBlank @Email @Size(max=250) String email,
        @NotBlank @Size(min=8, max=100) String password
) {}
