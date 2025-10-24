package com.example.reserva_aeropuerto.repository;

import com.example.reserva_aeropuerto.entity.Aerolinea;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AerolineaRepository extends JpaRepository<Aerolinea, Long> {
    boolean existsByNombreIgnoreCase(String nombre);
    Optional<Aerolinea> findByNombreIgnoreCase(String nombre);
}
