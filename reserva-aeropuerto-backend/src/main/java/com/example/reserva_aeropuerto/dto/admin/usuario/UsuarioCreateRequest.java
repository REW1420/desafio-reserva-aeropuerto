package com.example.reserva_aeropuerto.dto.admin.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record UsuarioCreateRequest(
        @NotBlank String nombre,
        @Email @NotBlank String email,
        @NotBlank String password,
        @NotNull Boolean activo,
        Set<String> roles // "ADMIN","USER"
) {}