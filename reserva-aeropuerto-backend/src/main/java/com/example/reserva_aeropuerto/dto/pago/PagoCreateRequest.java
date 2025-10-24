package com.example.reserva_aeropuerto.dto.pago;


import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PagoCreateRequest(
        @NotNull Long idReserva,
        @NotBlank String metodo,   // TARJETA / TRANSFERENCIA / EFECTIVO / OTRO
        @NotNull @DecimalMin(value="0.0", inclusive=true) BigDecimal monto,
        @Size(max=80) String referencia
) {}
