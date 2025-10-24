package com.example.reserva_aeropuerto.dto.admin.avion;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;



public record AvionCreateRequest(
        @NotBlank String matricula,
        @NotBlank String modelo,
        @Min(1) int capacidad,
        @NotNull Long idAerolinea,
        @NotNull Boolean activo
) {}