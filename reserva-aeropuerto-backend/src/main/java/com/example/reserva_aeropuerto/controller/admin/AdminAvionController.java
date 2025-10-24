package com.example.reserva_aeropuerto.controller.admin;

import com.example.reserva_aeropuerto.dto.admin.avion.AvionCreateRequest;
import com.example.reserva_aeropuerto.dto.admin.avion.AvionResponse;
import com.example.reserva_aeropuerto.dto.admin.avion.AvionUpdateRequest;

import com.example.reserva_aeropuerto.entity.Avion;
import com.example.reserva_aeropuerto.repository.AerolineaRepository;
import com.example.reserva_aeropuerto.repository.AvionRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/aviones")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminAvionController {

    private final AvionRepository repo;
    private final AerolineaRepository aerolineaRepo;

    @GetMapping
    public Page<AvionResponse> list(@RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        var p = repo.findAll(PageRequest.of(page, size, Sort.by("id").descending()));
        return p.map(a -> new AvionResponse(
                a.getId(),
                a.getMatricula(),
                a.getModelo(),
                a.getCapacidad(),
                a.getAerolinea() != null ? a.getAerolinea().getId() : null,
                a.getActivo()
        ));
    }

    @PostMapping
    public AvionResponse create(@Valid @RequestBody AvionCreateRequest req) {
        var aerolinea = aerolineaRepo.findById(req.idAerolinea())
                .orElseThrow(() -> new RuntimeException("Aerolínea no existe"));

        var a = new Avion();
        a.setMatricula(req.matricula());
        a.setModelo(req.modelo());
        a.setCapacidad(req.capacidad());
        a.setAerolinea(aerolinea);
        a.setActivo(req.activo());
        repo.save(a);

        return new AvionResponse(
                a.getId(), a.getMatricula(), a.getModelo(), a.getCapacidad(),
                aerolinea.getId(), a.getActivo()
        );
    }

    @PutMapping("/{id}")
    public AvionResponse update(@PathVariable Long id, @Valid @RequestBody AvionUpdateRequest req) {
        var a = repo.findById(id).orElseThrow(() -> new RuntimeException("Avión no existe"));
        var aerolinea = aerolineaRepo.findById(req.idAerolinea())
                .orElseThrow(() -> new RuntimeException("Aerolínea no existe"));

        a.setMatricula(req.matricula());
        a.setModelo(req.modelo());
        a.setCapacidad(req.capacidad());
        a.setAerolinea(aerolinea);
        a.setActivo(req.activo());

        return new AvionResponse(
                a.getId(), a.getMatricula(), a.getModelo(), a.getCapacidad(),
                aerolinea.getId(), a.getActivo()
        );
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repo.deleteById(id);
    }
}
