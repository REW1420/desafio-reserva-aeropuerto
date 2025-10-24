package com.example.reserva_aeropuerto.dto.reserva;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record ReservaCreateRequest(
        @NotNull Long idVuelo,
        @NotNull Long idPasajero,
        String asiento,
        BigDecimal precioTotal
) {}
