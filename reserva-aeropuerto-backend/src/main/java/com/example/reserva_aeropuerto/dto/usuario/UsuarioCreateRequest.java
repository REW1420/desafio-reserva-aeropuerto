package com.example.reserva_aeropuerto.dto.usuario;


import jakarta.validation.constraints.*;
import java.util.Set;

public record UsuarioCreateRequest(
        @NotBlank @Size(max=120) String nombre,
        @NotBlank @Email @Size(max=250) String email,
        @NotBlank @Size(min=8, max=100) String password,
        Set<String> roles  // si null → USER por defecto en servicio
) {}
