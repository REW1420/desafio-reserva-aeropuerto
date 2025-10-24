package com.example.reserva_aeropuerto.entity;


import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "vuelo",
        uniqueConstraints = @UniqueConstraint(name="uk_vuelo_codigo_salida", columnNames={"codigo","salida"}))
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Vuelo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 15)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ruta", nullable = false,
            foreignKey = @ForeignKey(name="fk_vuelo_ruta"))
    private Ruta ruta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_avion", nullable = false,
            foreignKey = @ForeignKey(name="fk_vuelo_avion"))
    private Avion avion;

    @Column(nullable = false)
    private LocalDateTime salida;

    @Column(nullable = false)
    private LocalDateTime llegada;

    @Column(name = "duracion_min", insertable = false, updatable = false)
    private Integer duracionMin;

    @Column(name = "tarifa_base", nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifaBase;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoVuelo estado;

    @Column(name = "asientos_disponibles")
    private Integer asientosDisponibles;

    public enum EstadoVuelo { PROGRAMADO, ABORDANDO, EN_VUELO, ATERRIZADO, CANCELADO }
}
