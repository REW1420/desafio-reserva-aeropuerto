package com.example.reserva_aeropuerto.repository;

import com.example.reserva_aeropuerto.entity.Ciudad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CiudadRepository extends JpaRepository<Ciudad, Integer> {
    List<Ciudad> findByPaisId(Integer idPais);
    boolean existsByNombreIgnoreCaseAndPaisId(String nombre, Integer idPais);
}
