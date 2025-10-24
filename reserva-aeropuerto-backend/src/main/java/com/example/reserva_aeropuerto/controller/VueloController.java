package com.example.reserva_aeropuerto.controller;

import com.example.reserva_aeropuerto.dto.vuelo.VueloResponse;
import com.example.reserva_aeropuerto.repository.VueloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class VueloController {

    private final VueloRepository vueloRepository;

    // Usuario (o público si quieres)
    @GetMapping("/vuelos")
    public Page<VueloResponse> list(Pageable pageable) {
        return vueloRepository.findAllConRuta(pageable)
                .map(VueloResponse::from);
    }

    // Si además deseas un público:
    // @GetMapping("/public/vuelos")
    // public Page<VueloResponse> listPublic(Pageable pageable) { ... mismo retorno ... }
}
