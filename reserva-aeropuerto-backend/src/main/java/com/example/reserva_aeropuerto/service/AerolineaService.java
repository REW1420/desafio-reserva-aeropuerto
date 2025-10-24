package com.example.reserva_aeropuerto.service;

import com.example.reserva_aeropuerto.dto.operacion.AerolineaRequest;
import com.example.reserva_aeropuerto.dto.operacion.AerolineaResponse;
import com.example.reserva_aeropuerto.entity.Aerolinea;
import com.example.reserva_aeropuerto.entity.Pais;
import com.example.reserva_aeropuerto.exception.ApiException;
import com.example.reserva_aeropuerto.exception.NotFoundException;
import com.example.reserva_aeropuerto.repository.AerolineaRepository;
import com.example.reserva_aeropuerto.repository.PaisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AerolineaService {
    private final AerolineaRepository aerolineaRepo;
    private final PaisRepository paisRepo;

    public List<AerolineaResponse> listar() {
        return aerolineaRepo.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public AerolineaResponse crear(AerolineaRequest req) {
        if (aerolineaRepo.existsByNombreIgnoreCase(req.nombre()))
            throw new ApiException("AEROLINEA_DUP","Nombre ya existe", HttpStatus.BAD_REQUEST);
        Pais pais = req.idPais()==null? null : paisRepo.findById(req.idPais())
                .orElseThrow(() -> new NotFoundException("País no existe"));
        Aerolinea a = Aerolinea.builder().nombre(req.nombre()).pais(pais).activo(req.activo()).build();
        aerolineaRepo.save(a);
        return toDto(a);
    }

    @Transactional
    public AerolineaResponse actualizar(Long id, AerolineaRequest req) {
        Aerolinea a = aerolineaRepo.findById(id).orElseThrow(() -> new NotFoundException("Aerolínea no existe"));
        if (!a.getNombre().equalsIgnoreCase(req.nombre()) && aerolineaRepo.existsByNombreIgnoreCase(req.nombre()))
            throw new ApiException("AEROLINEA_DUP","Nombre ya existe", HttpStatus.BAD_REQUEST);
        Pais pais = req.idPais()==null? null : paisRepo.findById(req.idPais())
                .orElseThrow(() -> new NotFoundException("País no existe"));
        a.setNombre(req.nombre()); a.setPais(pais); a.setActivo(req.activo());
        return toDto(a);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!aerolineaRepo.existsById(id)) throw new NotFoundException("Aerolínea no existe");
        aerolineaRepo.deleteById(id);
    }

    private AerolineaResponse toDto(Aerolinea a) {
        return new AerolineaResponse(a.getId(), a.getNombre(),
                a.getPais()==null? null : a.getPais().getId(),
                a.getPais()==null? null : a.getPais().getNombre(),
                Boolean.TRUE.equals(a.getActivo()));
    }
}
