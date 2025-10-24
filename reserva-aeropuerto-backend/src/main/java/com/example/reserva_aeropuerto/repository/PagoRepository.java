package com.example.reserva_aeropuerto.repository;

import com.example.reserva_aeropuerto.entity.Pago;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepository extends JpaRepository<Pago, Long> {
    Page<Pago> findByReservaId(Long idReserva, Pageable pageable);
}
