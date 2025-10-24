package com.example.reserva_aeropuerto.service;

import com.example.reserva_aeropuerto.dto.vuelo.VueloListResponse;
import com.example.reserva_aeropuerto.entity.Vuelo;
import com.example.reserva_aeropuerto.repository.VueloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VueloService {

    private final VueloRepository vueloRepository;

    @Transactional(readOnly = true)
    public List<VueloListResponse> listar() {
        List<Vuelo> vuelos = vueloRepository.findAllWithGraph();
        return vuelos.stream().map(v -> new VueloListResponse(
                v.getId(),
                v.getCodigo(),
                v.getRuta().getAerolinea().getNombre(),
                v.getRuta().getOrigen().getIata(),
                v.getRuta().getDestino().getIata(),
                v.getAvion().getModelo(),
                v.getAvion().getCapacidad(),
                v.getEstado().name(),          // si estado es Enum
                v.getSalida(),
                v.getLlegada(),
                v.getTarifaBase()
        )).toList();
    }

    @Transactional(readOnly = true)
    public VueloListResponse obtener(Long id) {
        var v = vueloRepository.findByIdWithGraph(id)
                .orElseThrow(() -> new RuntimeException("Vuelo no encontrado"));
        return new VueloListResponse(
                v.getId(),
                v.getCodigo(),
                v.getRuta().getAerolinea().getNombre(),
                v.getRuta().getOrigen().getIata(),
                v.getRuta().getDestino().getIata(),
                v.getAvion().getModelo(),
                v.getAvion().getCapacidad(),
                v.getEstado().name(),
                v.getSalida(),
                v.getLlegada(),
                v.getTarifaBase()
        );
    }
}
