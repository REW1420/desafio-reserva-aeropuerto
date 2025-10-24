package com.example.reserva_aeropuerto.controller;

import com.example.reserva_aeropuerto.dto.catalogo.*;
import com.example.reserva_aeropuerto.service.CatalogoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CatalogoController {

    private final CatalogoService service;

    // === PAISES ===
    @GetMapping("/paises")
    public List<PaisResponse> listarPaises() {
        return service.listarPaises();
    }

    @PostMapping("/paises")
    public PaisResponse crearPais(@Valid @RequestBody PaisRequest req) {
        return service.crearPais(req);
    }

    @PutMapping("/paises/{id}")
    public PaisResponse actualizarPais(@PathVariable Integer id, @Valid @RequestBody PaisRequest req) {
        return service.actualizarPais(id, req);
    }

    @DeleteMapping("/paises/{id}")
    public void eliminarPais(@PathVariable Integer id) {
        service.eliminarPais(id);
    }

    // === CIUDADES ===
    @GetMapping("/ciudades")
    public List<CiudadResponse> listarCiudades(@RequestParam(required = false) Integer paisId) {
        return service.listarCiudades(paisId);
    }

    @PostMapping("/ciudades")
    public CiudadResponse crearCiudad(@Valid @RequestBody CiudadRequest req) {
        return service.crearCiudad(req);
    }

    @PutMapping("/ciudades/{id}")
    public CiudadResponse actualizarCiudad(@PathVariable Integer id, @Valid @RequestBody CiudadRequest req) {
        return service.actualizarCiudad(id, req);
    }

    @DeleteMapping("/ciudades/{id}")
    public void eliminarCiudad(@PathVariable Integer id) {
        service.eliminarCiudad(id);
    }

    // === AEROPUERTOS ===
    @GetMapping("/aeropuertos")
    public List<AeropuertoResponse> listarAeropuertos(@RequestParam(required = false) Integer ciudadId,
                                                      @RequestParam(required = false) String iata) {
        return service.listarAeropuertos(ciudadId, iata);
    }

    @PostMapping("/aeropuertos")
    public AeropuertoResponse crearAeropuerto(@Valid @RequestBody AeropuertoRequest req) {
        return service.crearAeropuerto(req);
    }

    @PutMapping("/aeropuertos/{id}")
    public AeropuertoResponse actualizarAeropuerto(@PathVariable Integer id, @Valid @RequestBody AeropuertoRequest req) {
        return service.actualizarAeropuerto(id, req);
    }

    @DeleteMapping("/aeropuertos/{id}")
    public void eliminarAeropuerto(@PathVariable Integer id) {
        service.eliminarAeropuerto(id);
    }
}
