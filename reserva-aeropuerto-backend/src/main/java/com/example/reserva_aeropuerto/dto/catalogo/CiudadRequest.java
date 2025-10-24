package com.example.reserva_aeropuerto.dto.catalogo;


import jakarta.validation.constraints.*;

public record CiudadRequest(
        @NotBlank @Size(max=100) String nombre,
        @NotNull Integer idPais
) {}
