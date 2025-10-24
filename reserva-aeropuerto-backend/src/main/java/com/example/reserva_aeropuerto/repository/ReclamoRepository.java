package com.example.reserva_aeropuerto.repository;

import com.example.reserva_aeropuerto.entity.Reclamo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReclamoRepository extends JpaRepository<Reclamo, Long> {
    Page<Reclamo> findByUsuarioId(Integer idUsuario, Pageable pageable);
}
