package com.example.reserva_aeropuerto.dto.reclamo;


public record ReclamoResponse(
        Long id,
        Integer idUsuario,
        String usuarioEmail,
        Long idReserva,
        String estado,
        String descripcion,
        String creadoEn,
        String actualizadoEn
) {}
