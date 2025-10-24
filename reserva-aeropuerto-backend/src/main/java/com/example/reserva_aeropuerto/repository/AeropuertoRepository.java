package com.example.reserva_aeropuerto.repository;

import com.example.reserva_aeropuerto.entity.Aeropuerto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AeropuertoRepository extends JpaRepository<Aeropuerto, Integer> {
    Optional<Aeropuerto> findByIata(String iata);
    List<Aeropuerto> findByCiudadId(Integer idCiudad);
    boolean existsByIata(String iata);
}
