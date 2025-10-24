package com.example.reserva_aeropuerto.dto.reserva;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO alineado con ReservaService.toDto(...)
 * createdAt/updatedAt como String (formateado) para evitar conflictos de tipos.
 */
public record ReservaResponse(
        Long id,
        Long idVuelo,
        String vueloCodigo,
        LocalDateTime salida,
        LocalDateTime llegada,
        Integer duracionMin,
        Integer idUsuario,
        Long idPasajero,
        String pasajeroNombre,
        String asiento,
        String estado,
        BigDecimal precioTotal,
        String creadaEn,
        String actualizadaEn
) {}
