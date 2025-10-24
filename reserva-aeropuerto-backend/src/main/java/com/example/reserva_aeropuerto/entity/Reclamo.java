package com.example.reserva_aeropuerto.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity @Table(name = "reclamo")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Reclamo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false,
            foreignKey = @ForeignKey(name="fk_reclamo_usuario"))
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_reserva",
            foreignKey = @ForeignKey(name="fk_reclamo_reserva"))
    private Reserva reserva; // puede ser null

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private Estado estado;

    @Column(name="creado_en", updatable=false, insertable=false)
    private LocalDateTime creadoEn;

    @Column(name="actualizado_en", insertable=false)
    private LocalDateTime actualizadoEn;

    public enum Estado { ABIERTO, EN_PROCESO, CERRADO }
}
