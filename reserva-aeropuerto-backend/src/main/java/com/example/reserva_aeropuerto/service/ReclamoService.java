package com.example.reserva_aeropuerto.service;

import com.example.reserva_aeropuerto.dto.common.PagesResponse;
import com.example.reserva_aeropuerto.dto.reclamo.*;
import com.example.reserva_aeropuerto.entity.Reclamo;
import com.example.reserva_aeropuerto.entity.Reserva;
import com.example.reserva_aeropuerto.entity.Usuario;
import com.example.reserva_aeropuerto.exception.NotFoundException;
import com.example.reserva_aeropuerto.repository.ReclamoRepository;
import com.example.reserva_aeropuerto.repository.ReservaRepository;
import com.example.reserva_aeropuerto.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class ReclamoService {
    private final ReclamoRepository reclamoRepo;
    private final UsuarioRepository usuarioRepo;
    private final ReservaRepository reservaRepo;

    public PagesResponse<ReclamoResponse> listarPropios(Integer idUsuario, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        var p = reclamoRepo.findByUsuarioId(idUsuario, pageable);
        return new PagesResponse<>(p.map(this::toDto).getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages(), p.isLast());
    }

    public PagesResponse<ReclamoResponse> listarTodos(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        var p = reclamoRepo.findAll(pageable);
        return new PagesResponse<>(p.map(this::toDto).getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages(), p.isLast());
    }

    @Transactional
    public ReclamoResponse crear(ReclamoCreateRequest req) {
        Usuario u = usuarioRepo.findById(req.idUsuario()).orElseThrow(() -> new NotFoundException("Usuario no existe"));
        Reserva r = (req.idReserva()==null)? null :
                reservaRepo.findById(req.idReserva()).orElseThrow(() -> new NotFoundException("Reserva no existe"));
        Reclamo rec = Reclamo.builder()
                .usuario(u).reserva(r)
                .descripcion(req.descripcion())
                .estado(Reclamo.Estado.ABIERTO)
                .build();
        reclamoRepo.save(rec);
        return toDto(rec);
    }

    @Transactional
    public ReclamoResponse actualizar(Long id, ReclamoUpdateRequest req) {
        Reclamo rec = reclamoRepo.findById(id).orElseThrow(() -> new NotFoundException("Reclamo no existe"));
        if (req.descripcion()!=null) rec.setDescripcion(req.descripcion());
        if (req.estado()!=null) rec.setEstado(Reclamo.Estado.valueOf(req.estado()));
        return toDto(rec);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!reclamoRepo.existsById(id)) throw new NotFoundException("Reclamo no existe");
        reclamoRepo.deleteById(id);
    }

    private ReclamoResponse toDto(Reclamo r) {
        DateTimeFormatter f = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        return new ReclamoResponse(
                r.getId(),
                r.getUsuario().getId(),
                r.getUsuario().getEmail(),
                r.getReserva()==null? null : r.getReserva().getId(),
                r.getEstado().name(),
                r.getDescripcion(),
                r.getCreadoEn()==null? null : f.format(r.getCreadoEn()),
                r.getActualizadoEn()==null? null : f.format(r.getActualizadoEn())
        );
    }
}
