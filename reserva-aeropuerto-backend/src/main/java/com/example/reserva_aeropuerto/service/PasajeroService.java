package com.example.reserva_aeropuerto.service;

import com.example.reserva_aeropuerto.dto.pasajero.*;
import com.example.reserva_aeropuerto.entity.Pasajero;
import com.example.reserva_aeropuerto.exception.ApiException;
import com.example.reserva_aeropuerto.exception.NotFoundException;
import com.example.reserva_aeropuerto.repository.PasajeroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PasajeroService {
    private final PasajeroRepository pasajeroRepo;

    public List<PasajeroResponse> listar() {
        return pasajeroRepo.findAll().stream().map(this::toDto).toList();
    }

    public PasajeroResponse obtener(Long id) {
        Pasajero p = pasajeroRepo.findById(id).orElseThrow(() -> new NotFoundException("Pasajero no existe"));
        return toDto(p);
    }

    @Transactional
    public PasajeroResponse crear(PasajeroCreateRequest req) {
        if (pasajeroRepo.existsByPasaporte(req.pasaporte()))
            throw new ApiException("PASAPORTE_DUP","Pasaporte ya existe", HttpStatus.BAD_REQUEST);
        Pasajero p = Pasajero.builder()
                .nombreCompleto(req.nombreCompleto())
                .fechaNacimiento(req.fechaNacimiento())
                .pasaporte(req.pasaporte())
                .preferenciaAsiento(req.preferenciaAsiento())
                .build();
        pasajeroRepo.save(p);
        return toDto(p);
    }

    @Transactional
    public PasajeroResponse actualizar(Long id, PasajeroUpdateRequest req) {
        Pasajero p = pasajeroRepo.findById(id).orElseThrow(() -> new NotFoundException("Pasajero no existe"));
        if (req.nombreCompleto()!=null) p.setNombreCompleto(req.nombreCompleto());
        if (req.fechaNacimiento()!=null) p.setFechaNacimiento(req.fechaNacimiento());
        if (req.pasaporte()!=null) {
            if (!p.getPasaporte().equalsIgnoreCase(req.pasaporte()) && pasajeroRepo.existsByPasaporte(req.pasaporte()))
                throw new ApiException("PASAPORTE_DUP","Pasaporte ya existe", HttpStatus.BAD_REQUEST);
            p.setPasaporte(req.pasaporte());
        }
        if (req.preferenciaAsiento()!=null) p.setPreferenciaAsiento(req.preferenciaAsiento());
        return toDto(p);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!pasajeroRepo.existsById(id)) throw new NotFoundException("Pasajero no existe");
        pasajeroRepo.deleteById(id);
    }

    private PasajeroResponse toDto(Pasajero p) {
        return new PasajeroResponse(p.getId(), p.getNombreCompleto(), p.getFechaNacimiento(), p.getPasaporte(), p.getPreferenciaAsiento());
    }
}
