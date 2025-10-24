package com.example.reserva_aeropuerto.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "reserva",
        uniqueConstraints = {
                // Permite múltiples NULL en asiento y asegura unicidad solo cuando hay un asiento elegido
                @UniqueConstraint(name = "uk_asiento_por_vuelo", columnNames = {"id_vuelo", "asiento"})
        },
        indexes = {
                @Index(name = "ix_reserva_vuelo", columnList = "id_vuelo"),
                @Index(name = "ix_reserva_usuario", columnList = "id_usuario"),
                @Index(name = "ix_reserva_pasajero", columnList = "id_pasajero")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ==== Relaciones ====
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_vuelo", nullable = false,
            foreignKey = @ForeignKey(name = "fk_reserva_vuelo"))
    private Vuelo vuelo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false,
            foreignKey = @ForeignKey(name = "fk_reserva_usuario"))
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pasajero", nullable = false,
            foreignKey = @ForeignKey(name = "fk_reserva_pasajero"))
    private Pasajero pasajero;

    // ==== Datos de la reserva ====
    // Puede ser NULL mientras la reserva está en PENDIENTE
    @Column(length = 5)
    private String asiento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    @Builder.Default
    private ReservaEstado estado = ReservaEstado.PENDIENTE;

    @Column(name = "precio_total", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal precioTotal = BigDecimal.ZERO;

    // ==== Auditoría simple ====
    @Column(name = "creada_en", nullable = false, updatable = false)
    private LocalDateTime creadaEn;

    @Column(name = "actualizada_en", nullable = false)
    private LocalDateTime actualizadaEn;

    // ==== Callbacks para timestamps y defaults defensivos ====
    @PrePersist
    void prePersist() {
        final var now = LocalDateTime.now();
        if (estado == null) estado = ReservaEstado.PENDIENTE;
        if (precioTotal == null) precioTotal = BigDecimal.ZERO;
        if (creadaEn == null) creadaEn = now;
        actualizadaEn = now;
    }

    @PreUpdate
    void preUpdate() {
        if (precioTotal == null) precioTotal = BigDecimal.ZERO;
        actualizadaEn = LocalDateTime.now();
    }
}
