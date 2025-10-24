package com.example.reserva_aeropuerto.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "ciudad",
        uniqueConstraints = @UniqueConstraint(name="uk_ciudad", columnNames={"nombre","id_pais"}))
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Ciudad {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ciudad")
    private Integer id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pais", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ciudad_pais"))
    private Pais pais;
}
