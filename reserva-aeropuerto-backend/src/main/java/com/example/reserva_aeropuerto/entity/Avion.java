package com.example.reserva_aeropuerto.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "avion",
        uniqueConstraints = @UniqueConstraint(name="uk_avion_matricula", columnNames="matricula"))
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Avion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String matricula;

    @Column(nullable = false, length = 80)
    private String modelo;

    @Column(nullable = false)
    private Integer capacidad;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_aerolinea", nullable = false,
            foreignKey = @ForeignKey(name="fk_avion_aerolinea"))
    private Aerolinea aerolinea;

    @Column(nullable = false)
    private Boolean activo = true;
}
