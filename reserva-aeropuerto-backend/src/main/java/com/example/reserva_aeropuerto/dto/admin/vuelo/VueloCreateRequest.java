package com.example.reserva_aeropuerto.dto.admin.vuelo;

import com.example.reserva_aeropuerto.entity.Vuelo.EstadoVuelo;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VueloCreateRequest(
        @NotBlank String codigo,
        @NotNull Integer idRuta,            // <== INT en BD → Integer
        @NotNull Long idAvion,              // <== BIGINT en BD → Long
        @NotNull LocalDateTime salida,
        @NotNull LocalDateTime llegada,
        @NotNull @DecimalMin("0.00") BigDecimal tarifaBase,
        @NotNull EstadoVuelo estado
) {}
