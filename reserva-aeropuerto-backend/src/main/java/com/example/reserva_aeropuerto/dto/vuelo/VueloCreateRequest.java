package com.example.reserva_aeropuerto.dto.vuelo;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VueloCreateRequest(
        @NotBlank @Size(max=15) String codigo,
        @NotNull Integer idRuta,
        @NotNull Long idAvion,
        @NotNull LocalDateTime salida,
        @NotNull LocalDateTime llegada,
        @NotNull @DecimalMin(value="0.0", inclusive=true) BigDecimal tarifaBase,
        @NotBlank String estado  // PROGRAMADO, ABORDANDO, EN_VUELO, ATERRIZADO, CANCELADO
) {}
