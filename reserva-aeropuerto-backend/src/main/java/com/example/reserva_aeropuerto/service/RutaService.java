package com.example.reserva_aeropuerto.service;

import com.example.reserva_aeropuerto.dto.operacion.RutaRequest;
import com.example.reserva_aeropuerto.dto.operacion.RutaResponse;
import com.example.reserva_aeropuerto.entity.Aerolinea;
import com.example.reserva_aeropuerto.entity.Aeropuerto;
import com.example.reserva_aeropuerto.entity.Ruta;
import com.example.reserva_aeropuerto.exception.ApiException;
import com.example.reserva_aeropuerto.exception.NotFoundException;
import com.example.reserva_aeropuerto.repository.AerolineaRepository;
import com.example.reserva_aeropuerto.repository.AeropuertoRepository;
import com.example.reserva_aeropuerto.repository.RutaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RutaService {
    private final RutaRepository rutaRepo;
    private final AerolineaRepository aerolineaRepo;
    private final AeropuertoRepository aeropuertoRepo;

    public List<RutaResponse> listar(Long idAerolinea) {
        List<Ruta> l = (idAerolinea==null)? rutaRepo.findAll() : rutaRepo.findByAerolineaId(idAerolinea);
        return l.stream().map(this::toDto).toList();
    }

    @Transactional
    public RutaResponse crear(RutaRequest req) {
        if (rutaRepo.existsByAerolinea_IdAndOrigen_IdAndDestino_Id(req.idAerolinea(), req.idOrigen(), req.idDestino()))
            throw new ApiException("RUTA_DUP","Ruta ya existe para esa aerolínea", HttpStatus.BAD_REQUEST);
        Aerolinea a = aerolineaRepo.findById(req.idAerolinea())
                .orElseThrow(() -> new NotFoundException("Aerolínea no existe"));
        Aeropuerto o = aeropuertoRepo.findById(req.idOrigen())
                .orElseThrow(() -> new NotFoundException("Aeropuerto origen no existe"));
        Aeropuerto d = aeropuertoRepo.findById(req.idDestino())
                .orElseThrow(() -> new NotFoundException("Aeropuerto destino no existe"));

        Ruta r = Ruta.builder().aerolinea(a).origen(o).destino(d).build();
        rutaRepo.save(r);
        return toDto(r);
    }

    @Transactional
    public RutaResponse actualizar(Integer id, RutaRequest req) {
        Ruta r = rutaRepo.findById(id).orElseThrow(() -> new NotFoundException("Ruta no existe"));
        if (!rutaRepo.existsByAerolinea_IdAndOrigen_IdAndDestino_Id(req.idAerolinea(), req.idOrigen(), req.idDestino())
                || (r.getAerolinea().getId().equals(req.idAerolinea())
                && r.getOrigen().getId().equals(req.idOrigen())
                && r.getDestino().getId().equals(req.idDestino()))) {
            Aerolinea a = aerolineaRepo.findById(req.idAerolinea())
                    .orElseThrow(() -> new NotFoundException("Aerolínea no existe"));
            Aeropuerto o = aeropuertoRepo.findById(req.idOrigen())
                    .orElseThrow(() -> new NotFoundException("Aeropuerto origen no existe"));
            Aeropuerto d = aeropuertoRepo.findById(req.idDestino())
                    .orElseThrow(() -> new NotFoundException("Aeropuerto destino no existe"));
            r.setAerolinea(a); r.setOrigen(o); r.setDestino(d);
            return toDto(r);
        }
        throw new ApiException("RUTA_DUP","Ruta ya existe para esa aerolínea", HttpStatus.BAD_REQUEST);
    }

    @Transactional
    public void eliminar(Integer id) {
        if (!rutaRepo.existsById(id)) throw new NotFoundException("Ruta no existe");
        rutaRepo.deleteById(id);
    }

    private RutaResponse toDto(Ruta r) {
        return new RutaResponse(
                r.getId(),
                r.getAerolinea().getId(),
                r.getAerolinea().getNombre(),
                r.getOrigen().getId(),
                r.getOrigen().getIata(),
                r.getDestino().getId(),
                r.getDestino().getIata()
        );
    }
}
