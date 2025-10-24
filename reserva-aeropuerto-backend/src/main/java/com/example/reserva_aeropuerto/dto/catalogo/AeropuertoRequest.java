package com.example.reserva_aeropuerto.dto.catalogo;


import jakarta.validation.constraints.*;

public record AeropuertoRequest(
        @NotBlank @Pattern(regexp="^[A-Z]{3}$") String iata,
        @NotBlank @Size(max=120) String nombre,
        @NotNull Integer idCiudad
) {}
