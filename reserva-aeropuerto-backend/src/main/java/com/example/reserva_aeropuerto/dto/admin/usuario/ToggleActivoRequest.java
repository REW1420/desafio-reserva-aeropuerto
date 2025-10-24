package com.example.reserva_aeropuerto.dto.admin.usuario;

import jakarta.validation.constraints.NotNull;

public record ToggleActivoRequest(@NotNull Boolean activo) {}
