package com.example.reserva_aeropuerto.controller;

import com.example.reserva_aeropuerto.dto.common.PagesResponse;
import com.example.reserva_aeropuerto.dto.pago.*;
import com.example.reserva_aeropuerto.service.PagoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService service;

    @GetMapping
    public PagesResponse<PagoResponse> listar(@RequestParam(required = false) Long reservaId,
                                             @RequestParam(defaultValue="0") int page,
                                             @RequestParam(defaultValue="10") int size) {
        return service.listar(reservaId, page, size);
    }

    @PostMapping
    public PagoResponse crear(@Valid @RequestBody PagoCreateRequest req) {
        return service.crear(req);
    }

    @PutMapping("/{id}/estado")
    public PagoResponse actualizarEstado(@PathVariable Long id, @Valid @RequestBody PagoUpdateEstadoRequest req) {
        return service.actualizarEstado(id, req);
    }
}
