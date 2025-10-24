package com.example.reserva_aeropuerto.dto.admin.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record UsuarioUpdateRequest(
        @NotBlank String nombre,
        @NotNull Boolean activo,
        @Size(min = 6, max = 100) String password, // ← aquí está el campo que faltaba
        Set<String> roles
) {}