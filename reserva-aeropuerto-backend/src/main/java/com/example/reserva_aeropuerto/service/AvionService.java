package com.example.reserva_aeropuerto.service;

import com.example.reserva_aeropuerto.dto.operacion.AvionRequest;
import com.example.reserva_aeropuerto.dto.operacion.AvionResponse;
import com.example.reserva_aeropuerto.entity.Aerolinea;
import com.example.reserva_aeropuerto.entity.Avion;
import com.example.reserva_aeropuerto.exception.ApiException;
import com.example.reserva_aeropuerto.exception.NotFoundException;
import com.example.reserva_aeropuerto.repository.AerolineaRepository;
import com.example.reserva_aeropuerto.repository.AvionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AvionService {
    private final AvionRepository avionRepo;
    private final AerolineaRepository aerolineaRepo;

    public List<AvionResponse> listar(Long idAerolinea) {
        List<Avion> l = (idAerolinea==null)? avionRepo.findAll() : avionRepo.findByAerolineaId(idAerolinea);
        return l.stream().map(this::toDto).toList();
    }

    @Transactional
    public AvionResponse crear(AvionRequest req) {
        if (avionRepo.existsByMatricula(req.matricula()))
            throw new ApiException("MATRICULA_DUP","Matrícula ya existe", HttpStatus.BAD_REQUEST);
        Aerolinea a = aerolineaRepo.findById(req.idAerolinea())
                .orElseThrow(() -> new NotFoundException("Aerolínea no existe"));
        Avion v = Avion.builder()
                .matricula(req.matricula()).modelo(req.modelo()).capacidad(req.capacidad())
                .aerolinea(a).activo(req.activo()).build();
        avionRepo.save(v);
        return toDto(v);
    }

    @Transactional
    public AvionResponse actualizar(Long id, AvionRequest req) {
        Avion v = avionRepo.findById(id).orElseThrow(() -> new NotFoundException("Avión no existe"));
        if (!v.getMatricula().equalsIgnoreCase(req.matricula()) && avionRepo.existsByMatricula(req.matricula()))
            throw new ApiException("MATRICULA_DUP","Matrícula ya existe", HttpStatus.BAD_REQUEST);
        Aerolinea a = aerolineaRepo.findById(req.idAerolinea())
                .orElseThrow(() -> new NotFoundException("Aerolínea no existe"));
        v.setMatricula(req.matricula()); v.setModelo(req.modelo()); v.setCapacidad(req.capacidad());
        v.setAerolinea(a); v.setActivo(req.activo());
        return toDto(v);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!avionRepo.existsById(id)) throw new NotFoundException("Avión no existe");
        avionRepo.deleteById(id);
    }

    private AvionResponse toDto(Avion v) {
        return new AvionResponse(v.getId(), v.getMatricula(), v.getModelo(), v.getCapacidad(),
                v.getAerolinea().getId(), v.getAerolinea().getNombre(), Boolean.TRUE.equals(v.getActivo()));
    }
}
