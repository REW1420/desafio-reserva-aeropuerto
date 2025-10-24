package com.example.reserva_aeropuerto.dto.auth;

import java.util.Set;

public record MeResponse(
        Integer idUsuario,
        String nombre,
        String email,
        Set<String> roles,
        boolean activo
) {}
