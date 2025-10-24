package com.example.reserva_aeropuerto.controller.admin;

import com.example.reserva_aeropuerto.dto.admin.vuelo.*;
import com.example.reserva_aeropuerto.entity.Vuelo;
import com.example.reserva_aeropuerto.repository.AvionRepository;
import com.example.reserva_aeropuerto.repository.RutaRepository;
import com.example.reserva_aeropuerto.repository.VueloRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/vuelos")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminVueloController {

    private final VueloRepository repo;
    private final RutaRepository rutaRepo;
    private final AvionRepository avionRepo;

    @GetMapping
    public Page<VueloResponse> list(@RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        return repo.findAll(PageRequest.of(page, size, Sort.by("id").descending()))
                .map(v -> new VueloResponse(
                        v.getId(),
                        v.getCodigo(),
                        v.getRuta().getId(),
                        v.getAvion().getId(),
                        v.getSalida(),
                        v.getLlegada(),
                        v.getDuracionMin(),
                        v.getTarifaBase(),          // BigDecimal
                        v.getEstado().name(),       // String
                        v.getAsientosDisponibles()
                ));
    }

    @PostMapping
    public VueloResponse create(@Valid @RequestBody VueloCreateRequest req) {
        var ruta = rutaRepo.findById(req.idRuta())
                .orElseThrow(() -> new RuntimeException("Ruta no existe"));
        var avion = avionRepo.findById(req.idAvion())
                .orElseThrow(() -> new RuntimeException("Avión no existe"));

        var v = new Vuelo();
        v.setCodigo(req.codigo());
        v.setRuta(ruta);
        v.setAvion(avion);
        v.setSalida(req.salida());
        v.setLlegada(req.llegada());
        v.setTarifaBase(req.tarifaBase());                 // BigDecimal en DTO
        v.setEstado(convertirEstado(req.estado()));        // ✅ acepta String o Enum
        v.setAsientosDisponibles(avion.getCapacidad());

        repo.save(v);

        return new VueloResponse(
                v.getId(),
                v.getCodigo(),
                ruta.getId(),
                avion.getId(),
                v.getSalida(),
                v.getLlegada(),
                v.getDuracionMin(),
                v.getTarifaBase(),
                v.getEstado().name(),
                v.getAsientosDisponibles()
        );
    }

    @PutMapping("/{id}")
    public VueloResponse update(@PathVariable Long id,
                                @Valid @RequestBody VueloUpdateRequest req) {
        var v = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Vuelo no existe"));
        var ruta = rutaRepo.findById(req.idRuta())
                .orElseThrow(() -> new RuntimeException("Ruta no existe"));
        var avion = avionRepo.findById(req.idAvion())
                .orElseThrow(() -> new RuntimeException("Avión no existe"));

        v.setCodigo(req.codigo());
        v.setRuta(ruta);
        v.setAvion(avion);
        v.setSalida(req.salida());
        v.setLlegada(req.llegada());
        v.setTarifaBase(req.tarifaBase());                 // BigDecimal
        v.setEstado(convertirEstado(req.estado()));        // ✅ acepta String o Enum

        repo.save(v);

        return new VueloResponse(
                v.getId(),
                v.getCodigo(),
                ruta.getId(),
                avion.getId(),
                v.getSalida(),
                v.getLlegada(),
                v.getDuracionMin(),
                v.getTarifaBase(),
                v.getEstado().name(),
                v.getAsientosDisponibles()
        );
    }

    @PatchMapping("/{id}/estado")
    public VueloResponse cambiarEstado(@PathVariable Long id,
                                       @Valid @RequestBody VueloEstadoRequest req) {
        var v = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Vuelo no existe"));

        v.setEstado(convertirEstado(req.estado()));        // ✅ acepta String o Enum
        repo.save(v);

        return new VueloResponse(
                v.getId(),
                v.getCodigo(),
                v.getRuta().getId(),
                v.getAvion().getId(),
                v.getSalida(),
                v.getLlegada(),
                v.getDuracionMin(),
                v.getTarifaBase(),
                v.getEstado().name(),
                v.getAsientosDisponibles()
        );
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repo.deleteById(id);
    }

    // ==========================
    // Conversores estado
    // ==========================
    // Caso DTO con String:
    private Vuelo.EstadoVuelo convertirEstado(String estadoStr) {
        if (estadoStr == null) throw new IllegalArgumentException("estado es requerido");
        try {
            return Vuelo.EstadoVuelo.valueOf(estadoStr.trim().toUpperCase());
        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Estado inválido. Usa: PROGRAMADO, RETRASADO, CANCELADO o COMPLETADO"
            );
        }
    }

    // Caso DTO ya viene con Enum:
    private Vuelo.EstadoVuelo convertirEstado(Vuelo.EstadoVuelo estadoEnum) {
        if (estadoEnum == null) throw new IllegalArgumentException("estado es requerido");
        return estadoEnum;
    }
}
