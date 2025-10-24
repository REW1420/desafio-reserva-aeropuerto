package com.example.reserva_aeropuerto.repository;

import com.example.reserva_aeropuerto.entity.Ruta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RutaRepository extends JpaRepository<Ruta, Integer> {
    List<Ruta> findByAerolineaId(Long idAerolinea);
    Optional<Ruta> findByAerolineaIdAndOrigenIdAndDestinoId(Long idAerolinea, Integer idOrigen, Integer idDestino);
    boolean existsByAerolinea_IdAndOrigen_IdAndDestino_Id(Long idAerolinea, Integer idOrigen, Integer idDestino);
}
