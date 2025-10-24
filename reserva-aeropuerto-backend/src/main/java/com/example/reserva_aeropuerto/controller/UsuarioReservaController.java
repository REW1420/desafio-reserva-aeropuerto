package com.example.reserva_aeropuerto.controller;

import com.example.reserva_aeropuerto.dto.common.PagesResponse;
import com.example.reserva_aeropuerto.dto.reserva.ReservaCreateRequest;
import com.example.reserva_aeropuerto.dto.reserva.ReservaResponse;
import com.example.reserva_aeropuerto.security.UserPrincipal;
import com.example.reserva_aeropuerto.service.ReservaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/reservas")
@RequiredArgsConstructor
public class UsuarioReservaController {

    private final ReservaService service;

    @GetMapping
    public PagesResponse<ReservaResponse> listarPropias(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication auth) {
        var up = (UserPrincipal) auth.getPrincipal();
        return service.listarDelUsuario(up.getId(), page, size);
    }

    @PostMapping
    public ReservaResponse crear(@Valid @RequestBody ReservaCreateRequest req, Authentication auth) {
        var up = (UserPrincipal) auth.getPrincipal();
        return service.crear(up.getId(), req);
    }
}
