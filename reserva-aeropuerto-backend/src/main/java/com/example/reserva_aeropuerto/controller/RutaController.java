package com.example.reserva_aeropuerto.controller;

import com.example.reserva_aeropuerto.dto.operacion.RutaRequest;
import com.example.reserva_aeropuerto.dto.operacion.RutaResponse;
import com.example.reserva_aeropuerto.service.RutaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rutas")
@RequiredArgsConstructor
public class RutaController {

    private final RutaService service;

    @GetMapping
    public List<RutaResponse> listar(@RequestParam(required = false) Long aerolineaId) {
        return service.listar(aerolineaId);
    }

    @PostMapping
    public RutaResponse crear(@Valid @RequestBody RutaRequest req) {
        return service.crear(req);
    }

    @PutMapping("/{id}")
    public RutaResponse actualizar(@PathVariable Integer id, @Valid @RequestBody RutaRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }
}
