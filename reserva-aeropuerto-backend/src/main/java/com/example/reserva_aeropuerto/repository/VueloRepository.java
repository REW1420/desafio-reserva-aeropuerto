package com.example.reserva_aeropuerto.repository;

import com.example.reserva_aeropuerto.entity.Vuelo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VueloRepository extends JpaRepository<Vuelo, Long> {

    // Opción A: HQL + JOIN FETCH (carga todo el grafo necesario)
    @Query("""
    select v
    from Vuelo v
      join fetch v.ruta r
      join fetch r.origen ao
      join fetch r.destino ad
      join fetch r.aerolinea al
      join fetch v.avion avn
  """)
    List<Vuelo> findAllWithGraph();

    @Query("""
    select v
    from Vuelo v
      join fetch v.ruta r
      join fetch r.origen ao
      join fetch r.destino ad
      join fetch r.aerolinea al
      join fetch v.avion avn
    where v.id = :id
  """)
    Optional<Vuelo> findByIdWithGraph(Long id);

    // (Opcional) Opción B: @EntityGraph si prefieres sobre métodos por nombre
    // @EntityGraph(attributePaths = {"ruta", "ruta.origen", "ruta.destino", "ruta.aerolinea", "avion"})
    // List<Vuelo> findAll();




    @Query(value = """
            select v from Vuelo v
            join fetch v.ruta r
            join fetch r.origen o
            join fetch o.ciudad oc
            join fetch r.destino d
            join fetch d.ciudad dc
            """,
            countQuery = "select count(v) from Vuelo v")
    Page<Vuelo> findAllConRuta(Pageable pageable);

}
