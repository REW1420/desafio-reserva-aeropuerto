package com.example.reserva_aeropuerto.controller.admin;

import com.example.reserva_aeropuerto.dto.admin.aerolinea.AerolineaCreateRequest;
import com.example.reserva_aeropuerto.dto.admin.aerolinea.AerolineaResponse;
import com.example.reserva_aeropuerto.dto.admin.aerolinea.AerolineaUpdateRequest;
import com.example.reserva_aeropuerto.entity.Aerolinea;
import com.example.reserva_aeropuerto.repository.AerolineaRepository;
import com.example.reserva_aeropuerto.repository.PaisRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/aerolineas")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminAerolineaController {

    private final AerolineaRepository repo;
    private final PaisRepository paisRepo;

    @GetMapping
    public Page<AerolineaResponse> list(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size) {
        var p = repo.findAll(PageRequest.of(page, size, Sort.by("id").descending()));
        return p.map(a -> new AerolineaResponse(
                a.getId(),
                a.getNombre(),
                a.getPais() != null ? a.getPais().getId() : null, // 👈 getId()
                a.getActivo()
        ));
    }

    @PostMapping
    public AerolineaResponse create(@Valid @RequestBody AerolineaCreateRequest req) {
        var a = new Aerolinea();
        a.setNombre(req.nombre());
        a.setActivo(req.activo());

        if (req.idPais() != null) {
            var pais = paisRepo.findById(req.idPais())
                    .orElseThrow(() -> new RuntimeException("País no existe"));
            a.setPais(pais);
        } else {
            a.setPais(null);
        }

        repo.save(a);

        return new AerolineaResponse(
                a.getId(),
                a.getNombre(),
                a.getPais() != null ? a.getPais().getId() : null, // 👈 devolver el id real
                a.getActivo()
        );
    }

    @PutMapping("/{id}")
    public AerolineaResponse update(@PathVariable Long id,
                                    @Valid @RequestBody AerolineaUpdateRequest req) {
        var a = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Aerolínea no existe"));

        a.setNombre(req.nombre());
        a.setActivo(req.activo());

        if (req.idPais() != null) {
            var pais = paisRepo.findById(req.idPais())
                    .orElseThrow(() -> new RuntimeException("País no existe"));
            a.setPais(pais);
        } else {
            a.setPais(null);
        }

        // Si usas save explícito:
        repo.save(a);

        return new AerolineaResponse(
                a.getId(),
                a.getNombre(),
                a.getPais() != null ? a.getPais().getId() : null, // 👈 getId()
                a.getActivo()
        );
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repo.deleteById(id);
    }
}
