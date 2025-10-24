package com.example.reserva_aeropuerto.dto.reserva;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReservaListResponse(
        Long id,
        String estado,
        String codigoVuelo,
        String aerolinea,
        String origenIata,
        String destinoIata,
        String modeloAvion,
        Integer capacidadAvion,
        LocalDateTime salida,
        LocalDateTime llegada,
        BigDecimal precioTotal,
        Integer idUsuario,
        String emailUsuario,
        String pasajeroNombre,
        String asiento
) {}
