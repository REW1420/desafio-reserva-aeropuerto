package com.example.reserva_aeropuerto.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "ruta",
        uniqueConstraints = @UniqueConstraint(name = "uk_ruta", columnNames = {"id_aerolinea","id_origen","id_destino"})
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Ruta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Aerolínea propietaria de la ruta
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_aerolinea", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ruta_aerolinea"))
    private Aerolinea aerolinea;

    // Aeropuerto origen
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_origen", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ruta_origen"))
    private Aeropuerto origen;

    // Aeropuerto destino
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_destino", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ruta_destino"))
    private Aeropuerto destino;
}
