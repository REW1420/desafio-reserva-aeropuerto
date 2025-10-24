package com.example.reserva_aeropuerto.dto.operacion;



import jakarta.validation.constraints.*;

public record AvionRequest(
        @NotBlank @Size(max=20) String matricula,
        @NotBlank @Size(max=80) String modelo,
        @NotNull @Min(1) Integer capacidad,
        @NotNull Long idAerolinea,
        @NotNull Boolean activo
) {}
