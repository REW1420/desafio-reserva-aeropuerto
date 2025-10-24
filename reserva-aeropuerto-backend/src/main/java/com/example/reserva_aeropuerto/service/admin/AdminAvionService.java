package com.example.reserva_aeropuerto.service.admin;

import com.example.reserva_aeropuerto.dto.admin.avion.*;
import com.example.reserva_aeropuerto.entity.Avion;
import com.example.reserva_aeropuerto.entity.Aerolinea;
import com.example.reserva_aeropuerto.exception.BadRequestException;
import com.example.reserva_aeropuerto.exception.NotFoundException;
import com.example.reserva_aeropuerto.repository.AvionRepository;
import com.example.reserva_aeropuerto.repository.AerolineaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminAvionService {

    private final AvionRepository repo;
    private final AerolineaRepository aerolineaRepo;

    public List<AvionResponse> listar() {
        return repo.findAll().stream().map(this::toDto).toList();
    }

    public AvionResponse obtener(Long id) {
        Avion a = repo.findById(id).orElseThrow(() -> new NotFoundException("Avión no encontrado"));
        return toDto(a);
    }

    @Transactional
    public AvionResponse crear(AvionCreateRequest req) {
        Aerolinea aerolinea = aerolineaRepo.findById(req.idAerolinea())
                .orElseThrow(() -> new NotFoundException("Aerolínea no existe"));
        if (!Boolean.TRUE.equals(aerolinea.getActivo()))
            throw new BadRequestException("Aerolínea inactiva");

        Avion a = Avion.builder()
                .matricula(req.matricula())
                .modelo(req.modelo())
                .capacidad(req.capacidad())
                .aerolinea(aerolinea)
                .activo(Boolean.TRUE.equals(req.activo()))
                .build();
        repo.save(a);
        return toDto(a);
    }

    @Transactional
    public AvionResponse actualizar(Long id, AvionUpdateRequest req) {
        Avion a = repo.findById(id).orElseThrow(() -> new NotFoundException("Avión no encontrado"));
        if (!a.getAerolinea().getId().equals(req.idAerolinea())) {
            Aerolinea aerolinea = aerolineaRepo.findById(req.idAerolinea())
                    .orElseThrow(() -> new NotFoundException("Aerolínea no existe"));
            a.setAerolinea(aerolinea);
        }
        a.setMatricula(req.matricula());
        a.setModelo(req.modelo());
        a.setCapacidad(req.capacidad());
        a.setActivo(Boolean.TRUE.equals(req.activo()));
        return toDto(a);
    }

    @Transactional
    public void eliminar(Long id) {
        try {
            repo.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new BadRequestException("No se puede eliminar el avión: está referenciado por vuelos");
        }
    }

    private AvionResponse toDto(Avion a) {
        return new AvionResponse(
                a.getId(),
                a.getMatricula(),
                a.getModelo(),
                a.getCapacidad(),
                a.getAerolinea().getId(),
                a.getActivo()
        );
    }
}
