package com.example.reserva_aeropuerto.controller.admin;

import com.example.reserva_aeropuerto.dto.admin.ruta.*;
import com.example.reserva_aeropuerto.entity.Ruta;
import com.example.reserva_aeropuerto.repository.AerolineaRepository;
import com.example.reserva_aeropuerto.repository.AeropuertoRepository;
import com.example.reserva_aeropuerto.repository.RutaRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/rutas")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminRutaController {

    private final RutaRepository repo;
    private final AerolineaRepository aerolineaRepo;
    private final AeropuertoRepository aeropuertoRepo;

    @GetMapping
    public Page<RutaResponse> list(@RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size) {
        return repo.findAll(PageRequest.of(page, size, Sort.by("id").descending()))
                .map(r -> new RutaResponse(
                        r.getId(),
                        r.getAerolinea().getId(),
                        r.getOrigen() != null ? r.getOrigen().getId() : null,   // 👈 cambiado
                        r.getDestino() != null ? r.getDestino().getId() : null // 👈 cambiado
                ));
    }

    @PostMapping
    public RutaResponse create(@Valid @RequestBody RutaCreateRequest req) {
        var aer = aerolineaRepo.findById(req.idAerolinea())
                .orElseThrow(() -> new RuntimeException("Aerolínea no existe"));
        var ori = aeropuertoRepo.findById(req.idOrigen())
                .orElseThrow(() -> new RuntimeException("Aeropuerto origen no existe"));
        var des = aeropuertoRepo.findById(req.idDestino())
                .orElseThrow(() -> new RuntimeException("Aeropuerto destino no existe"));

        var r = new Ruta();
        r.setAerolinea(aer);
        r.setOrigen(ori);
        r.setDestino(des);
        repo.save(r);

        return new RutaResponse(
                r.getId(),
                aer.getId(),
                ori.getId(), // 👈 cambiado
                des.getId()  // 👈 cambiado
        );
    }

    @PutMapping("/{id}")
    public RutaResponse update(@PathVariable Integer id,
                               @Valid @RequestBody RutaUpdateRequest req) {
        var r = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Ruta no existe"));
        var aer = aerolineaRepo.findById(req.idAerolinea())
                .orElseThrow(() -> new RuntimeException("Aerolínea no existe"));
        var ori = aeropuertoRepo.findById(req.idOrigen())
                .orElseThrow(() -> new RuntimeException("Aeropuerto origen no existe"));
        var des = aeropuertoRepo.findById(req.idDestino())
                .orElseThrow(() -> new RuntimeException("Aeropuerto destino no existe"));

        r.setAerolinea(aer);
        r.setOrigen(ori);
        r.setDestino(des);
        repo.save(r);

        return new RutaResponse(
                r.getId(),
                aer.getId(),
                ori.getId(), // 👈 cambiado
                des.getId()  // 👈 cambiado
        );
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        repo.deleteById(id);
    }
}
