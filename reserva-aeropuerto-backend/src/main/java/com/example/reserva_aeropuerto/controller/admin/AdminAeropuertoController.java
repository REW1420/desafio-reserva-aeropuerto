package com.example.reserva_aeropuerto.controller.admin;

import com.example.reserva_aeropuerto.dto.admin.aeropuerto.*;
import com.example.reserva_aeropuerto.entity.Aeropuerto;
import com.example.reserva_aeropuerto.repository.AeropuertoRepository;
import com.example.reserva_aeropuerto.repository.CiudadRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/aeropuertos")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminAeropuertoController {

    private final AeropuertoRepository repo;
    private final CiudadRepository ciudadRepo;

    @GetMapping
    public Page<AeropuertoResponse> list(@RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "10") int size) {
        return repo.findAll(PageRequest.of(page, size, Sort.by("id").descending()))
                .map(a -> new AeropuertoResponse(
                        a.getId(),                // 👈 getId()
                        a.getIata(),
                        a.getNombre(),
                        a.getCiudad() != null ? a.getCiudad().getId() : null // 👈 getId()
                ));
    }

    @PostMapping
    public AeropuertoResponse create(@Valid @RequestBody AeropuertoCreateRequest req) {
        var c = ciudadRepo.findById(req.idCiudad())
                .orElseThrow(() -> new RuntimeException("Ciudad no existe"));
        var a = new Aeropuerto();
        a.setIata(req.iata());
        a.setNombre(req.nombre());
        a.setCiudad(c);
        repo.save(a);
        return new AeropuertoResponse(
                a.getId(),                    // 👈 getId()
                a.getIata(),
                a.getNombre(),
                c.getId()                     // 👈 getId()
        );
    }

    @PutMapping("/{id}")
    public AeropuertoResponse update(@PathVariable Integer id,
                                     @Valid @RequestBody AeropuertoUpdateRequest req) {
        var a = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Aeropuerto no existe"));
        var c = ciudadRepo.findById(req.idCiudad())
                .orElseThrow(() -> new RuntimeException("Ciudad no existe"));
        a.setIata(req.iata());
        a.setNombre(req.nombre());
        a.setCiudad(c);
        repo.save(a);
        return new AeropuertoResponse(
                a.getId(),                    // 👈 getId()
                a.getIata(),
                a.getNombre(),
                c.getId()                     // 👈 getId()
        );
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        repo.deleteById(id);
    }
}
