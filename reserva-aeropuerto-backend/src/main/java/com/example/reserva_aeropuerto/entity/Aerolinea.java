package com.example.reserva_aeropuerto.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "aerolinea",
        uniqueConstraints = @UniqueConstraint(name="uk_aerolinea_nombre", columnNames="nombre"))
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Aerolinea {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pais", foreignKey = @ForeignKey(name="fk_aerolinea_pais"))
    private Pais pais; // puede ser null (ON DELETE SET NULL)

    @Column(nullable = false)
    private Boolean activo = true;
}
