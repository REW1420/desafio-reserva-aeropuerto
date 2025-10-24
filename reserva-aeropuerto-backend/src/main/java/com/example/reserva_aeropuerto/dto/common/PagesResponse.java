package com.example.reserva_aeropuerto.dto.common;


import java.util.List;

public record PagesResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean last
) {}
