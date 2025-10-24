package com.example.reserva_aeropuerto.dto.admin.usuario;


import java.util.List;
import java.util.Set;

public record UsuarioResponse(
        Integer id,
        String nombre,
        String email,
        Boolean activo,
        Set<String> roles
) {}