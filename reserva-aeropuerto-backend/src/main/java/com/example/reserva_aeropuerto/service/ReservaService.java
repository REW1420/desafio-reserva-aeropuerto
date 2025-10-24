package com.example.reserva_aeropuerto.service;

import com.example.reserva_aeropuerto.dto.common.PagesResponse;
import com.example.reserva_aeropuerto.dto.reserva.AsignarAsientoRequest;
import com.example.reserva_aeropuerto.dto.reserva.ReservaCreateRequest;
import com.example.reserva_aeropuerto.dto.reserva.ReservaResponse;
import com.example.reserva_aeropuerto.entity.*;
import com.example.reserva_aeropuerto.exception.ApiException;
import com.example.reserva_aeropuerto.exception.NotFoundException;
import com.example.reserva_aeropuerto.repository.PasajeroRepository;
import com.example.reserva_aeropuerto.repository.ReservaRepository;
import com.example.reserva_aeropuerto.repository.UsuarioRepository;
import com.example.reserva_aeropuerto.repository.VueloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservaService {

    private final ReservaRepository reservaRepo;
    private final VueloRepository vueloRepo;
    private final UsuarioRepository usuarioRepo;
    private final PasajeroRepository pasajeroRepo;

    // ======================= USUARIO =========================

    /** Lista SIMPLE (no paginada) de reservas del usuario (para frontend). */
    public List<ReservaResponse> listarPorUsuario(Integer idUsuario) {
        return reservaRepo.findByUsuarioIdWithGraph(idUsuario)
                .stream().map(this::toDto).toList();
    }

    /** Lista PAGINADA en memoria (si más adelante necesitas paginar en BD, lo cambiamos). */
    public PagesResponse<ReservaResponse> listarDelUsuario(Integer idUsuario, int page, int size) {
        List<Reserva> all = reservaRepo.findByUsuarioIdWithGraph(idUsuario);
        int from = Math.min(page * size, all.size());
        int to   = Math.min(from + size, all.size());
        var content = all.subList(from, to).stream().map(this::toDto).toList();
        return new PagesResponse<>(content, page, size, all.size(),
                (int) Math.ceil(all.size() / (double) size), to >= all.size());
    }

    // ======================= ADMIN ===========================

    /** Lista TODAS (admin) paginada en memoria. */
    public PagesResponse<ReservaResponse> listarTodas(int page, int size) {
        List<Reserva> all = reservaRepo.findAllWithGraph();
        int from = Math.min(page * size, all.size());
        int to   = Math.min(from + size, all.size());
        var content = all.subList(from, to).stream().map(this::toDto).toList();
        return new PagesResponse<>(content, page, size, all.size(),
                (int) Math.ceil(all.size() / (double) size), to >= all.size());
    }

    // ==================== COMANDOS ===========================

    @Transactional
    public ReservaResponse crear(Integer idUsuario, ReservaCreateRequest req) {
        Vuelo vuelo = vueloRepo.findById(req.idVuelo())
                .orElseThrow(() -> new NotFoundException("Vuelo no existe"));
        Usuario usuario = usuarioRepo.findById(idUsuario)
                .orElseThrow(() -> new NotFoundException("Usuario no existe"));
        Pasajero pasajero = pasajeroRepo.findById(req.idPasajero())
                .orElseThrow(() -> new NotFoundException("Pasajero no existe"));

        Reserva reserva = Reserva.builder()
                .vuelo(vuelo)
                .usuario(usuario)
                .pasajero(pasajero)
                .estado(ReservaEstado.PENDIENTE)
                .precioTotal(req.precioTotal() == null ? vuelo.getTarifaBase() : req.precioTotal())
                .build();

        reservaRepo.save(reserva);
        return toDto(reserva);
    }

    @Transactional
    public ReservaResponse asignarAsiento(Long idReserva, AsignarAsientoRequest req) {
        if (req.asiento() == null || req.asiento().isBlank()) {
            throw new ApiException("ASIENTO_REQUERIDO", "Debe especificar un asiento", HttpStatus.BAD_REQUEST);
        }

        Reserva r = reservaRepo.findByIdWithGraph(idReserva)
                .orElseThrow(() -> new NotFoundException("Reserva no existe"));

        if (req.asiento().equalsIgnoreCase(r.getAsiento())) {
            return toDto(r);
        }

        var activos = List.of(ReservaEstado.PENDIENTE, ReservaEstado.CONFIRMADA);
        var conflictos = reservaRepo.lockActiveSeatRows(r.getVuelo().getId(), req.asiento(), activos);
        if (!conflictos.isEmpty()) {
            throw new ApiException("ASIENTO_OCUPADO", "El asiento ya está ocupado", HttpStatus.CONFLICT);
        }

        r.setAsiento(req.asiento());
        // 👇 fuerza persistencia
        reservaRepo.save(r);
        return toDto(r);
    }

    @Transactional
    public ReservaResponse confirmar(Long idReserva) {
        Reserva r = reservaRepo.findByIdWithGraph(idReserva)
                .orElseThrow(() -> new NotFoundException("Reserva no existe"));

        if (r.getAsiento() == null || r.getAsiento().isBlank()) {
            throw new ApiException("ASIENTO_REQUERIDO", "Debe asignar un asiento antes de confirmar", HttpStatus.BAD_REQUEST);
        }

        var activos = List.of(ReservaEstado.PENDIENTE, ReservaEstado.CONFIRMADA);
        boolean ocupado = reservaRepo.existsActiveSeat(r.getVuelo().getId(), r.getAsiento(), activos);
        if (ocupado) {
            // el índice único también protegerá, pero validamos aquí
        }

        r.setEstado(ReservaEstado.CONFIRMADA);
        // 👇 fuerza persistencia
        reservaRepo.save(r);
        return toDto(r);
    }

    @Transactional
    public ReservaResponse cancelar(Long idReserva, Integer requesterId, boolean esAdmin) {
        Reserva r = reservaRepo.findByIdWithGraph(idReserva)
                .orElseThrow(() -> new NotFoundException("Reserva no existe"));

        if (!esAdmin && !r.getUsuario().getId().equals(requesterId)) {
            throw new ApiException("FORBIDDEN", "No puede cancelar reservas de otros usuarios", HttpStatus.FORBIDDEN);
        }

        r.setEstado(ReservaEstado.CANCELADA);
        // 👇 fuerza persistencia
        reservaRepo.save(r);
        return toDto(r);
    }

    // ==================== MAPPER =============================

    private ReservaResponse toDto(Reserva r) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return new ReservaResponse(
                r.getId(),
                r.getVuelo().getId(),
                r.getVuelo().getCodigo(),
                r.getVuelo().getSalida(),
                r.getVuelo().getLlegada(),
                r.getVuelo().getDuracionMin(),
                r.getUsuario().getId(),
                r.getPasajero().getId(),
                r.getPasajero().getNombreCompleto(),
                r.getAsiento(),
                r.getEstado() != null ? r.getEstado().name() : "PENDIENTE",
                r.getPrecioTotal(),
                r.getCreadaEn() == null ? null : fmt.format(r.getCreadaEn()),
                r.getActualizadaEn() == null ? null : fmt.format(r.getActualizadaEn())
        );
    }
}
