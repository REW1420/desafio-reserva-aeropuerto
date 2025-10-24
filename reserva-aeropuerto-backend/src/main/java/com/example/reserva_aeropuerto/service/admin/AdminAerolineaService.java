package com.example.reserva_aeropuerto.service.admin;

import com.example.reserva_aeropuerto.dto.admin.aerolinea.*;
import com.example.reserva_aeropuerto.entity.Aerolinea;
import com.example.reserva_aeropuerto.entity.Pais;
import com.example.reserva_aeropuerto.exception.BadRequestException;
import com.example.reserva_aeropuerto.exception.NotFoundException;
import com.example.reserva_aeropuerto.repository.AerolineaRepository;
import com.example.reserva_aeropuerto.repository.PaisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminAerolineaService {

    private final AerolineaRepository repo;
    private final PaisRepository paisRepo;

    public List<AerolineaResponse> listar() {
        return repo.findAll()
                .stream().map(this::toDto).toList();
    }

    public AerolineaResponse obtener(Long id) {
        Aerolinea a = repo.findById(id).orElseThrow(() -> new NotFoundException("Aerolínea no encontrada"));
        return toDto(a);
    }

    @Transactional
    public AerolineaResponse crear(AerolineaCreateRequest req) {
        Pais pais = null;
        if (req.idPais() != null) {
            pais = paisRepo.findById(req.idPais())
                    .orElseThrow(() -> new NotFoundException("País no encontrado"));
        }

        Aerolinea a = Aerolinea.builder()
                .nombre(req.nombre())
                .pais(pais)
                .activo(Boolean.TRUE.equals(req.activo()))
                .build();

        repo.save(a);
        return toDto(a);
    }

    @Transactional
    public AerolineaResponse actualizar(Long id, AerolineaUpdateRequest req) {
        Aerolinea a = repo.findById(id).orElseThrow(() -> new NotFoundException("Aerolínea no encontrada"));

        Pais pais = null;
        if (req.idPais() != null) {
            pais = paisRepo.findById(req.idPais())
                    .orElseThrow(() -> new NotFoundException("País no encontrado"));
        }

        a.setNombre(req.nombre());
        a.setPais(pais);
        a.setActivo(Boolean.TRUE.equals(req.activo()));

        return toDto(a);
    }

    @Transactional
    public void eliminar(Long id) {
        try {
            repo.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new BadRequestException("No se puede eliminar la aerolínea: está referenciada por aviones o rutas");
        }
    }

    private AerolineaResponse toDto(Aerolinea a) {
        return new AerolineaResponse(
                a.getId(),
                a.getNombre(),
                a.getPais() != null ? a.getPais().getId() : null,
                a.getActivo()
        );
    }
}
