package com.example.reserva_aeropuerto.controller.admin;

import com.example.reserva_aeropuerto.dto.common.PagesResponse;
import com.example.reserva_aeropuerto.dto.reserva.AsignarAsientoRequest;
import com.example.reserva_aeropuerto.dto.reserva.ReservaResponse;
import com.example.reserva_aeropuerto.service.ReservaService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/reservas")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminReservaController {

    private final ReservaService reservaService;

    @GetMapping
    public PagesResponse<ReservaResponse> list(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size) {
        return reservaService.listarTodas(page, size);
    }

    @PatchMapping("/{id}/asiento")
    public ReservaResponse asignarAsiento(@PathVariable Long id, @RequestBody AsignarAsientoRequest req) {
        return reservaService.asignarAsiento(id, req);
    }

    @PostMapping("/{id}/confirmar")
    public ReservaResponse confirmar(@PathVariable Long id) {
        return reservaService.confirmar(id);
    }

    @PostMapping("/{id}/cancelar")
    public ReservaResponse cancelar(@PathVariable Long id) {
        // Admin siempre puede cancelar; requesterId = null y esAdmin=true
        return reservaService.cancelar(id, null, true);
    }
}
