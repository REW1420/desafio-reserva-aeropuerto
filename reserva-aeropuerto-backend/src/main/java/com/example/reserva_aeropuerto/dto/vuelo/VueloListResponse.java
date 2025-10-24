package com.example.reserva_aeropuerto.dto.vuelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VueloListResponse(
        Long id,
        String codigo,
        String aerolinea,
        String origenIata,
        String destinoIata,
        String modeloAvion,
        Integer capacidadAvion,
        String estado,
        LocalDateTime salida,
        LocalDateTime llegada,
        BigDecimal tarifaBase
) {}
