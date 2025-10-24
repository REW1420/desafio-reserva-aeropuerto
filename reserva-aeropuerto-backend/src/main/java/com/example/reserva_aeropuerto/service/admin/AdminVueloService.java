package com.example.reserva_aeropuerto.service.admin;

import com.example.reserva_aeropuerto.dto.admin.vuelo.VueloCreateRequest;
import com.example.reserva_aeropuerto.dto.admin.vuelo.VueloResponse;
import com.example.reserva_aeropuerto.dto.admin.vuelo.VueloUpdateRequest;
import com.example.reserva_aeropuerto.entity.Avion;
import com.example.reserva_aeropuerto.entity.Ruta;
import com.example.reserva_aeropuerto.entity.Vuelo;
import com.example.reserva_aeropuerto.exception.NotFoundException;
import com.example.reserva_aeropuerto.repository.AvionRepository;
import com.example.reserva_aeropuerto.repository.RutaRepository;
import com.example.reserva_aeropuerto.repository.VueloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminVueloService {

    private final VueloRepository vueloRepo;
    private final RutaRepository rutaRepo;
    private final AvionRepository avionRepo;

    public List<VueloResponse> listar() {
        return vueloRepo.findAll().stream().map(this::toDto).toList();
    }

    public VueloResponse obtener(Long id) {
        Vuelo v = vueloRepo.findById(id).orElseThrow(() -> new NotFoundException("Vuelo no encontrado"));
        return toDto(v);
    }

    @Transactional
    public VueloResponse crear(VueloCreateRequest req) {
        Ruta ruta = rutaRepo.findById(req.idRuta())
                .orElseThrow(() -> new NotFoundException("Ruta no encontrada"));
        Avion avion = avionRepo.findById(req.idAvion())
                .orElseThrow(() -> new NotFoundException("Avión no encontrado"));

        Vuelo v = Vuelo.builder()
                .codigo(req.codigo())
                .ruta(ruta)
                .avion(avion)
                .salida(req.salida())
                .llegada(req.llegada())
                .tarifaBase(req.tarifaBase())
                .estado(req.estado())
                .asientosDisponibles(null) // triggers lo recalculan
                .build();

        vueloRepo.save(v);
        return toDto(v);
    }

    @Transactional
    public VueloResponse actualizar(Long id, VueloUpdateRequest req) {
        Vuelo v = vueloRepo.findById(id).orElseThrow(() -> new NotFoundException("Vuelo no encontrado"));
        Ruta ruta = rutaRepo.findById(req.idRuta())
                .orElseThrow(() -> new NotFoundException("Ruta no encontrada"));
        Avion avion = avionRepo.findById(req.idAvion())
                .orElseThrow(() -> new NotFoundException("Avión no encontrado"));

        v.setCodigo(req.codigo());
        v.setRuta(ruta);
        v.setAvion(avion);
        v.setSalida(req.salida());
        v.setLlegada(req.llegada());
        v.setTarifaBase(req.tarifaBase());
        v.setEstado(req.estado());

        return toDto(v);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!vueloRepo.existsById(id)) throw new NotFoundException("Vuelo no encontrado");
        vueloRepo.deleteById(id);
    }

    private VueloResponse toDto(Vuelo v) {
        return new VueloResponse(
                v.getId(),
                v.getCodigo(),
                v.getRuta().getId(),          // Integer
                v.getAvion().getId(),         // Long
                v.getSalida(),
                v.getLlegada(),
                v.getDuracionMin(),           // Integer (columna generada)
                v.getTarifaBase(),            // BigDecimal
                v.getEstado().name(),         // String
                v.getAsientosDisponibles()
        );
    }
}
