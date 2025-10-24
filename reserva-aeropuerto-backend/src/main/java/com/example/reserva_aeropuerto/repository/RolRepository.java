package com.example.reserva_aeropuerto.repository;

import com.example.reserva_aeropuerto.entity.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Integer> {
    Optional<Rol> findByNombre(String nombre); // ADMIN / USER
}
