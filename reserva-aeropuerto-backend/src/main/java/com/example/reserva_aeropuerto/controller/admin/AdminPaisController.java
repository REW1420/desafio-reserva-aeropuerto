package com.example.reserva_aeropuerto.controller.admin;

import com.example.reserva_aeropuerto.dto.admin.catalogo.PaisRequest;
import com.example.reserva_aeropuerto.dto.admin.catalogo.PaisResponse;
import com.example.reserva_aeropuerto.entity.Pais;
import com.example.reserva_aeropuerto.repository.PaisRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/paises")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminPaisController {
    private final PaisRepository repo;

    @GetMapping
    public Page<PaisResponse> list(@RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "20") int size) {
        var p = repo.findAll(PageRequest.of(page, size, Sort.by("id").descending()));
        return p.map(a -> new PaisResponse(a.getId(), a.getNombre(), a.getCodigoIso2()));
    }

    @PostMapping
    public PaisResponse create(@Valid @RequestBody PaisRequest req) {
        var e = new Pais();
        e.setNombre(req.nombre());
        e.setCodigoIso2(req.codigoIso2().toUpperCase());
        repo.save(e);
        return new PaisResponse(e.getId(), e.getNombre(), e.getCodigoIso2());
    }

    @PutMapping("/{id}")
    public PaisResponse update(@PathVariable Integer id, @Valid @RequestBody PaisRequest req) {
        var e = repo.findById(id).orElseThrow(() -> new RuntimeException("País no existe"));
        e.setNombre(req.nombre());
        e.setCodigoIso2(req.codigoIso2().toUpperCase());
        return new PaisResponse(e.getId(), e.getNombre(), e.getCodigoIso2());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        repo.deleteById(id);
    }
}
