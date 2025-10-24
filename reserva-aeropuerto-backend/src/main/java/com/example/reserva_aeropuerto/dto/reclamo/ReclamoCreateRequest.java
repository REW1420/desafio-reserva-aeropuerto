package com.example.reserva_aeropuerto.dto.reclamo;


import jakarta.validation.constraints.*;

public record ReclamoCreateRequest(
        @NotNull Integer idUsuario,  // o inferir del token en backend
        Long idReserva,              // opcional
        @NotBlank String descripcion
) {}
