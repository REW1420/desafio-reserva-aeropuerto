package com.example.reserva_aeropuerto.service;

import com.example.reserva_aeropuerto.dto.common.PagesResponse;
import com.example.reserva_aeropuerto.dto.pago.*;
import com.example.reserva_aeropuerto.entity.Pago;
import com.example.reserva_aeropuerto.entity.Reserva;
import com.example.reserva_aeropuerto.exception.ApiException;
import com.example.reserva_aeropuerto.exception.NotFoundException;
import com.example.reserva_aeropuerto.repository.PagoRepository;
import com.example.reserva_aeropuerto.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class PagoService {
    private final PagoRepository pagoRepo;
    private final ReservaRepository reservaRepo;

    public PagesResponse<PagoResponse> listar(Long idReserva, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        var p = (idReserva==null) ? pagoRepo.findAll(pageable) : pagoRepo.findByReservaId(idReserva, pageable);
        return new PagesResponse<>(p.map(this::toDto).getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages(), p.isLast());
    }

    @Transactional
    public PagoResponse crear(PagoCreateRequest req) {
        Reserva r = reservaRepo.findById(req.idReserva()).orElseThrow(() -> new NotFoundException("Reserva no existe"));
        Pago.Metodo metodo = Pago.Metodo.valueOf(req.metodo());
        if (req.monto().signum() < 0) throw new ApiException("MONTO_INVALIDO","Monto debe ser >= 0", HttpStatus.BAD_REQUEST);
        Pago p = Pago.builder()
                .reserva(r).metodo(metodo).monto(req.monto())
                .estado(Pago.Estado.PENDIENTE)
                .referencia(req.referencia())
                .build();
        pagoRepo.save(p);
        return toDto(p);
    }

    @Transactional
    public PagoResponse actualizarEstado(Long id, PagoUpdateEstadoRequest req) {
        Pago p = pagoRepo.findById(id).orElseThrow(() -> new NotFoundException("Pago no existe"));
        Pago.Estado estado = Pago.Estado.valueOf(req.estado());
        p.setEstado(estado);
        p.setPagadoEn(req.pagadoEn());
        return toDto(p);
    }

    private PagoResponse toDto(Pago p) {
        DateTimeFormatter f = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        return new PagoResponse(
                p.getId(),
                p.getReserva().getId(),
                p.getMetodo().name(),
                p.getMonto(),
                p.getEstado().name(),
                p.getReferencia(),
                p.getPagadoEn()==null? null : f.format(p.getPagadoEn()),
                p.getCreadoEn()==null? null : f.format(p.getCreadoEn())
        );
    }
}
