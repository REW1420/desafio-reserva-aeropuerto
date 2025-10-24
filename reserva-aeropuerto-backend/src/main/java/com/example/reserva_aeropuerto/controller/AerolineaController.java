package com.example.reserva_aeropuerto.controller;

import com.example.reserva_aeropuerto.dto.operacion.AerolineaRequest;
import com.example.reserva_aeropuerto.dto.operacion.AerolineaResponse;
import com.example.reserva_aeropuerto.service.AerolineaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/aerolineas")
@RequiredArgsConstructor
public class AerolineaController {

    private final AerolineaService service;

    @GetMapping
    public List<AerolineaResponse> listar() {
        return service.listar();
    }

    @PostMapping
    public AerolineaResponse crear(@Valid @RequestBody AerolineaRequest req) {
        return service.crear(req);
    }

    @PutMapping("/{id}")
    public AerolineaResponse actualizar(@PathVariable Long id, @Valid @RequestBody AerolineaRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
