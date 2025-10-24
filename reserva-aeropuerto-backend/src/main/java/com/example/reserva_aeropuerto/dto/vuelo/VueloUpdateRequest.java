package com.example.reserva_aeropuerto.dto.vuelo;


import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VueloUpdateRequest(
        @Size(max=15) String codigo,
        Integer idRuta,
        Long idAvion,
        LocalDateTime salida,
        LocalDateTime llegada,
        @DecimalMin(value="0.0", inclusive=true) BigDecimal tarifaBase,
        String estado
) {}
