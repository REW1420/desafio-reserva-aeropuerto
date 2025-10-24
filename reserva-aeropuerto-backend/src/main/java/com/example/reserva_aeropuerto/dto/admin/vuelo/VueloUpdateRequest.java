package com.example.reserva_aeropuerto.dto.admin.vuelo;

import com.example.reserva_aeropuerto.entity.Vuelo.EstadoVuelo;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VueloUpdateRequest(
        @NotBlank String codigo,
        @NotNull Integer idRuta,            // <== Integer
        @NotNull Long idAvion,              // <== Long
        @NotNull LocalDateTime salida,
        @NotNull LocalDateTime llegada,
        @NotNull @DecimalMin("0.00") BigDecimal tarifaBase,
        @NotNull EstadoVuelo estado
) {}
