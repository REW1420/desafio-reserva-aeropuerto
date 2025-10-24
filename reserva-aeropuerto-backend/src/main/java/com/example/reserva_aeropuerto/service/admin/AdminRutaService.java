package com.example.reserva_aeropuerto.service.admin;

import com.example.reserva_aeropuerto.dto.admin.ruta.*;
import com.example.reserva_aeropuerto.entity.Aerolinea;
import com.example.reserva_aeropuerto.entity.Aeropuerto;
import com.example.reserva_aeropuerto.entity.Ruta;
import com.example.reserva_aeropuerto.exception.BadRequestException;
import com.example.reserva_aeropuerto.exception.NotFoundException;
import com.example.reserva_aeropuerto.repository.AerolineaRepository;
import com.example.reserva_aeropuerto.repository.AeropuertoRepository;
import com.example.reserva_aeropuerto.repository.RutaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminRutaService {

    private final RutaRepository repo;
    private final AerolineaRepository aerolineaRepo;
    private final AeropuertoRepository aeropuertoRepo;

    public List<RutaResponse> listar() {
        return repo.findAll().stream().map(this::toDto).toList();
    }

    public RutaResponse obtener(Integer id) {
        Ruta r = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Ruta no encontrada"));
        return toDto(r);
    }

    @Transactional
    public RutaResponse crear(RutaCreateRequest req) {
        if (req.idOrigen().equals(req.idDestino())) {
            throw new BadRequestException("El aeropuerto de origen no puede ser igual al de destino");
        }

        Aerolinea a = aerolineaRepo.findById(req.idAerolinea())
                .orElseThrow(() -> new NotFoundException("Aerolínea no encontrada"));

        Aeropuerto origen = aeropuertoRepo.findById(req.idOrigen())
                .orElseThrow(() -> new NotFoundException("Aeropuerto origen no encontrado"));
        Aeropuerto destino = aeropuertoRepo.findById(req.idDestino())
                .orElseThrow(() -> new NotFoundException("Aeropuerto destino no encontrado"));

        if (repo.existsByAerolinea_IdAndOrigen_IdAndDestino_Id(a.getId(), origen.getId(), destino.getId())) {
            throw new BadRequestException("La ruta ya existe para esa aerolínea");
        }

        Ruta r = Ruta.builder()
                .aerolinea(a)
                .origen(origen)
                .destino(destino)
                .build();

        repo.save(r);
        return toDto(r);
    }

    @Transactional
    public RutaResponse actualizar(Integer id, RutaUpdateRequest req) {
        if (req.idOrigen().equals(req.idDestino())) {
            throw new BadRequestException("El aeropuerto de origen no puede ser igual al de destino");
        }

        Ruta r = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Ruta no encontrada"));

        Aerolinea a = aerolineaRepo.findById(req.idAerolinea())
                .orElseThrow(() -> new NotFoundException("Aerolínea no encontrada"));

        Aeropuerto origen = aeropuertoRepo.findById(req.idOrigen())
                .orElseThrow(() -> new NotFoundException("Aeropuerto origen no encontrado"));
        Aeropuerto destino = aeropuertoRepo.findById(req.idDestino())
                .orElseThrow(() -> new NotFoundException("Aeropuerto destino no encontrado"));

        // Validar duplicidad si cambian algo
        boolean yaExiste = repo.existsByAerolinea_IdAndOrigen_IdAndDestino_Id(
                a.getId(), origen.getId(), destino.getId());
        if (yaExiste && !(r.getAerolinea().getId().equals(a.getId())
                && r.getOrigen().getId().equals(origen.getId())
                && r.getDestino().getId().equals(destino.getId()))) {
            throw new BadRequestException("Ya existe otra ruta con esos datos");
        }

        r.setAerolinea(a);
        r.setOrigen(origen);
        r.setDestino(destino);

        return toDto(r);
    }

    @Transactional
    public void eliminar(Integer id) {
        try {
            repo.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new BadRequestException("No se puede eliminar la ruta: está referenciada por vuelos");
        }
    }

    private RutaResponse toDto(Ruta r) {
        return new RutaResponse(
                r.getId(),
                r.getAerolinea() != null ? r.getAerolinea().getId() : null,
                r.getOrigen() != null ? r.getOrigen().getId() : null,
                r.getDestino() != null ? r.getDestino().getId() : null
        );
    }
}
