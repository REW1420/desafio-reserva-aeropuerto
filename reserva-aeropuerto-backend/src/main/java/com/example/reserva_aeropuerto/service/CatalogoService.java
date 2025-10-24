package com.example.reserva_aeropuerto.service;

import com.example.reserva_aeropuerto.dto.catalogo.*;
import com.example.reserva_aeropuerto.entity.*;
import com.example.reserva_aeropuerto.exception.ApiException;
import com.example.reserva_aeropuerto.exception.NotFoundException;
import com.example.reserva_aeropuerto.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogoService {

    private final PaisRepository paisRepo;
    private final CiudadRepository ciudadRepo;
    private final AeropuertoRepository aeropuertoRepo;

    // ==== PAIS ====
    public List<PaisResponse> listarPaises() {
        return paisRepo.findAll().stream().map(p -> new PaisResponse(p.getId(), p.getNombre(), p.getCodigoIso2())).toList();
    }

    @Transactional
    public PaisResponse crearPais(PaisRequest req) {
        if (paisRepo.existsByNombreIgnoreCase(req.nombre()))
            throw new ApiException("PAIS_DUP","País duplicado", HttpStatus.BAD_REQUEST);
        Pais p = Pais.builder().nombre(req.nombre()).codigoIso2(req.codigoIso2()).build();
        paisRepo.save(p);
        return new PaisResponse(p.getId(), p.getNombre(), p.getCodigoIso2());
    }

    @Transactional
    public PaisResponse actualizarPais(Integer id, PaisRequest req) {
        Pais p = paisRepo.findById(id).orElseThrow(() -> new NotFoundException("País no existe"));
        p.setNombre(req.nombre()); p.setCodigoIso2(req.codigoIso2());
        return new PaisResponse(p.getId(), p.getNombre(), p.getCodigoIso2());
    }

    @Transactional
    public void eliminarPais(Integer id) {
        if (!paisRepo.existsById(id)) throw new NotFoundException("País no existe");
        paisRepo.deleteById(id);
    }

    // ==== CIUDAD ====
    public List<CiudadResponse> listarCiudades(Integer idPais) {
        List<Ciudad> l = (idPais == null) ? ciudadRepo.findAll() : ciudadRepo.findByPaisId(idPais);
        return l.stream().map(c -> new CiudadResponse(c.getId(), c.getNombre(), c.getPais().getId(), c.getPais().getNombre())).toList();
    }

    @Transactional
    public CiudadResponse crearCiudad(CiudadRequest req) {
        if (ciudadRepo.existsByNombreIgnoreCaseAndPaisId(req.nombre(), req.idPais()))
            throw new ApiException("CIUDAD_DUP","Ciudad duplicada en el país", HttpStatus.BAD_REQUEST);
        Pais pais = paisRepo.findById(req.idPais()).orElseThrow(() -> new NotFoundException("País no existe"));
        Ciudad c = Ciudad.builder().nombre(req.nombre()).pais(pais).build();
        ciudadRepo.save(c);
        return new CiudadResponse(c.getId(), c.getNombre(), pais.getId(), pais.getNombre());
    }

    @Transactional
    public CiudadResponse actualizarCiudad(Integer id, CiudadRequest req) {
        Ciudad c = ciudadRepo.findById(id).orElseThrow(() -> new NotFoundException("Ciudad no existe"));
        if (!c.getNombre().equalsIgnoreCase(req.nombre()) &&
                ciudadRepo.existsByNombreIgnoreCaseAndPaisId(req.nombre(), req.idPais()))
            throw new ApiException("CIUDAD_DUP","Ciudad duplicada en el país", HttpStatus.BAD_REQUEST);
        Pais pais = paisRepo.findById(req.idPais()).orElseThrow(() -> new NotFoundException("País no existe"));
        c.setNombre(req.nombre()); c.setPais(pais);
        return new CiudadResponse(c.getId(), c.getNombre(), pais.getId(), pais.getNombre());
    }

    @Transactional
    public void eliminarCiudad(Integer id) {
        if (!ciudadRepo.existsById(id)) throw new NotFoundException("Ciudad no existe");
        ciudadRepo.deleteById(id);
    }

    // ==== AEROPUERTO ====
    public List<AeropuertoResponse> listarAeropuertos(Integer idCiudad, String iata) {
        List<Aeropuerto> l;
        if (iata != null && !iata.isBlank()) {
            Aeropuerto a = aeropuertoRepo.findByIata(iata).orElseThrow(() -> new NotFoundException("Aeropuerto no existe"));
            l = List.of(a);
        } else if (idCiudad != null) {
            l = aeropuertoRepo.findByCiudadId(idCiudad);
        } else {
            l = aeropuertoRepo.findAll();
        }
        return l.stream().map(this::toAeropuertoResponse).toList();
    }

    @Transactional
    public AeropuertoResponse crearAeropuerto(AeropuertoRequest req) {
        if (aeropuertoRepo.existsByIata(req.iata()))
            throw new ApiException("IATA_DUP","IATA ya existe", HttpStatus.BAD_REQUEST);
        Ciudad c = ciudadRepo.findById(req.idCiudad()).orElseThrow(() -> new NotFoundException("Ciudad no existe"));
        Aeropuerto a = Aeropuerto.builder().iata(req.iata()).nombre(req.nombre()).ciudad(c).build();
        aeropuertoRepo.save(a);
        return toAeropuertoResponse(a);
    }

    @Transactional
    public AeropuertoResponse actualizarAeropuerto(Integer id, AeropuertoRequest req) {
        Aeropuerto a = aeropuertoRepo.findById(id).orElseThrow(() -> new NotFoundException("Aeropuerto no existe"));
        if (!a.getIata().equalsIgnoreCase(req.iata()) && aeropuertoRepo.existsByIata(req.iata()))
            throw new ApiException("IATA_DUP","IATA ya existe", HttpStatus.BAD_REQUEST);
        Ciudad c = ciudadRepo.findById(req.idCiudad()).orElseThrow(() -> new NotFoundException("Ciudad no existe"));
        a.setIata(req.iata()); a.setNombre(req.nombre()); a.setCiudad(c);
        return toAeropuertoResponse(a);
    }

    @Transactional
    public void eliminarAeropuerto(Integer id) {
        if (!aeropuertoRepo.existsById(id)) throw new NotFoundException("Aeropuerto no existe");
        aeropuertoRepo.deleteById(id);
    }

    private AeropuertoResponse toAeropuertoResponse(Aeropuerto a) {
        var c = a.getCiudad(); var p = c.getPais();
        return new AeropuertoResponse(a.getId(), a.getIata(), a.getNombre(),
                c.getId(), c.getNombre(), p.getId(), p.getNombre());
    }
}
