package com.example.reserva_aeropuerto.controller;

import com.example.reserva_aeropuerto.dto.common.PagesResponse;
import com.example.reserva_aeropuerto.dto.reclamo.*;
import com.example.reserva_aeropuerto.security.UserPrincipal;
import com.example.reserva_aeropuerto.service.ReclamoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reclamos")
@RequiredArgsConstructor
public class ReclamoController {

    private final ReclamoService service;

    // Usuario autenticado: sus reclamos
    @GetMapping
    public PagesResponse<ReclamoResponse> listarPropios(@RequestParam(defaultValue="0") int page,
                                                       @RequestParam(defaultValue="10") int size,
                                                       Authentication auth) {
        UserPrincipal up = (UserPrincipal) auth.getPrincipal();
        return service.listarPropios(up.getId(), page, size);
    }

    // Admin: todos (opcional, proteger en SecurityConfig)
    @GetMapping("/admin")
    public PagesResponse<ReclamoResponse> listarTodos(@RequestParam(defaultValue="0") int page,
                                                     @RequestParam(defaultValue="10") int size) {
        return service.listarTodos(page, size);
    }

    @PostMapping
    public ReclamoResponse crear(@Valid @RequestBody ReclamoCreateRequest req) {
        return service.crear(req);
    }

    @PutMapping("/{id}")
    public ReclamoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ReclamoUpdateRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
