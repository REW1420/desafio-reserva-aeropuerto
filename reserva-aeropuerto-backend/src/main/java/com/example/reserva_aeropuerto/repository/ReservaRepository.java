package com.example.reserva_aeropuerto.repository;

import com.example.reserva_aeropuerto.entity.Reserva;
import com.example.reserva_aeropuerto.entity.ReservaEstado;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    /** Lista todas con grafo completo para evitar LazyInitialization. */
    @Query("""
    select r
    from Reserva r
      join fetch r.vuelo v
      join fetch v.ruta ruta
      join fetch ruta.origen ao
      join fetch ruta.destino ad
      join fetch ruta.aerolinea al
      join fetch v.avion avn
      join fetch r.usuario u
      join fetch r.pasajero p
  """)
    List<Reserva> findAllWithGraph();

    /** Una reserva por id con grafo. */
    @Query("""
    select r
    from Reserva r
      join fetch r.vuelo v
      join fetch v.ruta ruta
      join fetch ruta.origen ao
      join fetch ruta.destino ad
      join fetch ruta.aerolinea al
      join fetch v.avion avn
      join fetch r.usuario u
      join fetch r.pasajero p
    where r.id = :id
  """)
    Optional<Reserva> findByIdWithGraph(@Param("id") Long id);

    /** Reservas de un usuario con grafo (para "Mis reservas"). */
    @Query("""
    select r
    from Reserva r
      join fetch r.vuelo v
      join fetch v.ruta ruta
      join fetch ruta.origen ao
      join fetch ruta.destino ad
      join fetch ruta.aerolinea al
      join fetch v.avion avn
      join fetch r.usuario u
      join fetch r.pasajero p
    where u.id = :idUsuario
    order by r.id desc
  """)
    List<Reserva> findByUsuarioIdWithGraph(@Param("idUsuario") Integer idUsuario);

    /** Validación rápida (sin bloqueo) para saber si un asiento está tomado en estados activos. */
    @Query("""
    select (count(r) > 0)
    from Reserva r
    where r.vuelo.id = :idVuelo
      and r.asiento = :asiento
      and r.estado in :estados
  """)
    boolean existsActiveSeat(
            @Param("idVuelo") Long idVuelo,
            @Param("asiento") String asiento,
            @Param("estados") Collection<ReservaEstado> estados
    );

    /**
     * Validación con bloqueo pesimista para evitar carreras.
     * IMPORTANTE: no uses "for update" en la query; @Lock se encarga.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    select r
    from Reserva r
    where r.vuelo.id = :idVuelo
      and r.asiento = :asiento
      and r.estado in :estados
  """)
    List<Reserva> lockActiveSeatRows(
            @Param("idVuelo") Long idVuelo,
            @Param("asiento") String asiento,
            @Param("estados") Collection<ReservaEstado> estados
    );














    // 🔹 Todas las reservas de un usuario (para “Mis reservas”)
    @Query("""
        select r from Reserva r
        join fetch r.vuelo v
        join fetch v.ruta ruta
        join fetch ruta.origen o
        join fetch ruta.destino d
        where r.usuario.id = :idUsuario
        order by r.id desc
    """)
    List<Reserva> findByUsuarioIdWithVuelo(@Param("idUsuario") Integer idUsuario);

    // 🔹 Todas las reservas para el panel Admin
    @Query("""
        select r from Reserva r
        join fetch r.vuelo v
        join fetch v.ruta ruta
        join fetch ruta.origen o
        join fetch ruta.destino d
        join fetch r.usuario u
        order by r.id desc
    """)
    List<Reserva> findAllWithDetails();

    // 🔹 Verifica si un asiento ya está tomado
    @Query("""
        select (count(r) > 0)
        from Reserva r
        where r.vuelo.id = :idVuelo
        and r.asiento = :asiento
        and r.estado in :estados
    """)
    boolean existsActiveSeat(
            @Param("idVuelo") Long idVuelo,
            @Param("asiento") String asiento,
            @Param("estados") List<ReservaEstado> estados
    );
}
