package com.example.reserva_aeropuerto.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "pais")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Pais {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pais")
    private Integer id;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(name = "codigo_iso2", nullable = false, unique = true, length = 2)
    private String codigoIso2;
}
