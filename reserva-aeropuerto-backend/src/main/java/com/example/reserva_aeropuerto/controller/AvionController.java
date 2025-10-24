package com.example.reserva_aeropuerto.controller;

import com.example.reserva_aeropuerto.dto.operacion.AvionRequest;
import com.example.reserva_aeropuerto.dto.operacion.AvionResponse;
import com.example.reserva_aeropuerto.service.AvionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/aviones")
@RequiredArgsConstructor
public class AvionController {

    private final AvionService service;

    @GetMapping
    public List<AvionResponse> listar(@RequestParam(required = false) Long aerolineaId) {
        return service.listar(aerolineaId);
    }

    @PostMapping
    public AvionResponse crear(@Valid @RequestBody AvionRequest req) {
        return service.crear(req);
    }

    @PutMapping("/{id}")
    public AvionResponse actualizar(@PathVariable Long id, @Valid @RequestBody AvionRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
