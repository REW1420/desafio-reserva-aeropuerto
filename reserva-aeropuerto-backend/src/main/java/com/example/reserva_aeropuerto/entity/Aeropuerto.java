package com.example.reserva_aeropuerto.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "aeropuerto")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Aeropuerto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_aeropuerto")
    private Integer id;

    @Column(nullable = false, length = 3, unique = true)
    private String iata;

    @Column(nullable = false, length = 120)
    private String nombre;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_ciudad", nullable = false,
            foreignKey = @ForeignKey(name = "fk_aeropuerto_ciudad"))
    private Ciudad ciudad;
}
