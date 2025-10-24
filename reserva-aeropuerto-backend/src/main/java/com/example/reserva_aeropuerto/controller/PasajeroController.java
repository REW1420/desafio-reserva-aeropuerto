package com.example.reserva_aeropuerto.controller;

import com.example.reserva_aeropuerto.dto.pasajero.*;
import com.example.reserva_aeropuerto.service.PasajeroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pasajeros")
@RequiredArgsConstructor
public class PasajeroController {

    private final PasajeroService service;

    @GetMapping
    public List<PasajeroResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public PasajeroResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    public PasajeroResponse crear(@Valid @RequestBody PasajeroCreateRequest req) {
        return service.crear(req);
    }

    @PutMapping("/{id}")
    public PasajeroResponse actualizar(@PathVariable Long id, @Valid @RequestBody PasajeroUpdateRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
