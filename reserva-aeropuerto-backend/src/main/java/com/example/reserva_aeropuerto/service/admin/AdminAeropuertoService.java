package com.example.reserva_aeropuerto.service.admin;

import com.example.reserva_aeropuerto.dto.admin.aeropuerto.*;
import com.example.reserva_aeropuerto.entity.Aeropuerto;
import com.example.reserva_aeropuerto.entity.Ciudad;
import com.example.reserva_aeropuerto.exception.BadRequestException;
import com.example.reserva_aeropuerto.exception.NotFoundException;
import com.example.reserva_aeropuerto.repository.AeropuertoRepository;
import com.example.reserva_aeropuerto.repository.CiudadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminAeropuertoService {

    private final AeropuertoRepository repo;
    private final CiudadRepository ciudadRepo;

    public List<AeropuertoResponse> listar() {
        return repo.findAll().stream().map(this::toDto).toList();
    }

    public AeropuertoResponse obtener(Integer id) {
        Aeropuerto a = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Aeropuerto no encontrado"));
        return toDto(a);
    }

    @Transactional
    public AeropuertoResponse crear(AeropuertoCreateRequest req) {
        if (repo.existsByIata(req.iata())) {
            throw new BadRequestException("IATA ya existe");
        }
        Ciudad c = ciudadRepo.findById(req.idCiudad())
                .orElseThrow(() -> new NotFoundException("Ciudad no encontrada"));

        Aeropuerto a = Aeropuerto.builder()
                .iata(req.iata().toUpperCase())
                .nombre(req.nombre())
                .ciudad(c)
                .build();

        repo.save(a);
        return toDto(a);
    }

    @Transactional
    public AeropuertoResponse actualizar(Integer id, AeropuertoUpdateRequest req) {
        Aeropuerto a = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Aeropuerto no encontrado"));

        // Validación IATA duplicada (si la cambian)
        repo.findByIata(req.iata().toUpperCase()).ifPresent(exist -> {
            if (!exist.getId().equals(id)) {
                throw new BadRequestException("IATA ya existe en otro aeropuerto");
            }
        });

        Ciudad c = ciudadRepo.findById(req.idCiudad())
                .orElseThrow(() -> new NotFoundException("Ciudad no encontrada"));

        a.setIata(req.iata().toUpperCase());
        a.setNombre(req.nombre());
        a.setCiudad(c);

        return toDto(a);
    }

    @Transactional
    public void eliminar(Integer id) {
        try {
            repo.deleteById(id);
        } catch (DataIntegrityViolationException ex) {
            throw new BadRequestException("No se puede eliminar: está referenciado por rutas");
        }
    }

    private AeropuertoResponse toDto(Aeropuerto a) {
        return new AeropuertoResponse(
                a.getId(),
                a.getIata(),
                a.getNombre(),
                a.getCiudad() != null ? a.getCiudad().getId() : null
        );
    }
}
