package com.example.reserva_aeropuerto.dto.catalogo;


import jakarta.validation.constraints.*;

public record PaisRequest(
        @NotBlank @Size(max=100) String nombre,
        @NotBlank @Pattern(regexp="^[A-Z]{2}$") String codigoIso2
) {}
