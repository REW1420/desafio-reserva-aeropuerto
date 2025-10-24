package com.example.reserva_aeropuerto.repository;

import com.example.reserva_aeropuerto.entity.Pais;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaisRepository extends JpaRepository<Pais, Integer> {
    Optional<Pais> findByCodigoIso2(String codigoIso2);
    boolean existsByNombreIgnoreCase(String nombre);
}
