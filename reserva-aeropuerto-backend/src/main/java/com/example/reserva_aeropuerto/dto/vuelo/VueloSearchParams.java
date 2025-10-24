package com.example.reserva_aeropuerto.dto.vuelo;


import java.time.LocalDateTime;

public record VueloSearchParams(
        String origenIata,
        String destinoIata,
        LocalDateTime desde,
        LocalDateTime hasta,
        Integer page,
        Integer size
) {}
