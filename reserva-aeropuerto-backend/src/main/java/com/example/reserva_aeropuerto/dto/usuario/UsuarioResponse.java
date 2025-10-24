package com.example.reserva_aeropuerto.dto.usuario;

import java.util.Set;

public record UsuarioResponse(
        Integer id,
        String nombre,
        String email,
        Boolean activo,
        Set<String> roles
) {}
