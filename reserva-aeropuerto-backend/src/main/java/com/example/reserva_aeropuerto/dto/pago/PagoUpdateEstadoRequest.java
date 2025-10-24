package com.example.reserva_aeropuerto.dto.pago;


import java.time.LocalDateTime;
import jakarta.validation.constraints.*;

public record PagoUpdateEstadoRequest(
        @NotBlank String estado,   // PENDIENTE / APROBADO / RECHAZADO / ANULADO
        LocalDateTime pagadoEn     // opcional; setear cuando APROBADO
) {}
