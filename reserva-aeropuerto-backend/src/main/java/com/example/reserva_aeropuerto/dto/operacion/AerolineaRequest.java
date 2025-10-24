package com.example.reserva_aeropuerto.dto.operacion;


import jakarta.validation.constraints.*;

public record AerolineaRequest(
        @NotBlank @Size(max=150) String nombre,
        Integer idPais,          // puede ser null
        @NotNull Boolean activo
) {}
