package com.example.reserva_aeropuerto.repository;

import com.example.reserva_aeropuerto.entity.Pasajero;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasajeroRepository extends JpaRepository<Pasajero, Long> {
    Optional<Pasajero> findByPasaporte(String pasaporte);
    boolean existsByPasaporte(String pasaporte);
}
