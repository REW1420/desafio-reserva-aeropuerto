package com.example.reserva_aeropuerto.controller.admin;

import com.example.reserva_aeropuerto.dto.admin.catalogo.CiudadRequest;
import com.example.reserva_aeropuerto.dto.admin.catalogo.CiudadResponse;
import com.example.reserva_aeropuerto.entity.Ciudad;
import com.example.reserva_aeropuerto.repository.CiudadRepository;
import com.example.reserva_aeropuerto.repository.PaisRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/ciudades")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminCiudadController {
    private final CiudadRepository repo;
    private final PaisRepository paisRepo;

    @GetMapping
    public Page<CiudadResponse> list(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "20") int size) {
        var p = repo.findAll(PageRequest.of(page, size, Sort.by("id").descending()));
        return p.map(c -> new CiudadResponse(
                c.getId(),
                c.getNombre(),
                c.getPais() != null ? c.getPais().getId() : null
        ));
    }

    @PostMapping
    public CiudadResponse create(@Valid @RequestBody CiudadRequest req) {
        var pais = paisRepo.findById(req.idPais()).orElseThrow(() -> new RuntimeException("País no existe"));
        var e = new Ciudad();
        e.setNombre(req.nombre());
        e.setPais(pais);
        repo.save(e);
        return new CiudadResponse(e.getId(), e.getNombre(), pais.getId());
    }

    @PutMapping("/{id}")
    public CiudadResponse update(@PathVariable Integer id, @Valid @RequestBody CiudadRequest req) {
        var e = repo.findById(id).orElseThrow(() -> new RuntimeException("Ciudad no existe"));
        var pais = paisRepo.findById(req.idPais()).orElseThrow(() -> new RuntimeException("País no existe"));
        e.setNombre(req.nombre());
        e.setPais(pais);
        return new CiudadResponse(e.getId(), e.getNombre(), pais.getId());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        repo.deleteById(id);
    }
}
