package com.example.reserva_aeropuerto.dto.admin.vuelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VueloResponse(
        Long id,
        String codigo,
        Integer idRuta,
        Long idAvion,
        LocalDateTime salida,
        LocalDateTime llegada,
        Integer duracionMin,
        BigDecimal tarifaBase,     // <== BigDecimal
        String estado,             // <== String (v.getEstado().name())
        Integer asientosDisponibles
) {}
