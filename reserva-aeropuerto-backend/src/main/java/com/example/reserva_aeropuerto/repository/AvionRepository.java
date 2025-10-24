package com.example.reserva_aeropuerto.repository;

import com.example.reserva_aeropuerto.entity.Avion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AvionRepository extends JpaRepository<Avion, Long> {
    Optional<Avion> findByMatricula(String matricula);
    boolean existsByMatricula(String matricula);
    List<Avion> findByAerolineaId(Long idAerolinea);
}
