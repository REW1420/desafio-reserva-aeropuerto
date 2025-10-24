package com.example.reserva_aeropuerto.dto.pago;


import java.math.BigDecimal;

public record PagoResponse(
        Long id,
        Long idReserva,
        String metodo,
        BigDecimal monto,
        String estado,
        String referencia,
        String pagadoEn,
        String creadoEn
) {}
