package com.example.reserva_aeropuerto.dto.usuario;


import jakarta.validation.constraints.*;
import java.util.Set;

public record UsuarioUpdateRequest(
        @Size(max=120) String nombre,
        @Email @Size(max=250) String email,
        Boolean activo,
        Set<String> roles
) {}
