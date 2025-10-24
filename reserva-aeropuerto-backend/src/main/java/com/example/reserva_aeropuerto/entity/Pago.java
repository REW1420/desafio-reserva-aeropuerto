package com.example.reserva_aeropuerto.entity;


import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "pago")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Pago {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_reserva", nullable = false,
            foreignKey = @ForeignKey(name="fk_pago_reserva"))
    private Reserva reserva;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Metodo metodo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Estado estado;

    @Column(length = 80)
    private String referencia;

    @Column(name="pagado_en")
    private LocalDateTime pagadoEn;

    @Column(name="creado_en", updatable=false, insertable=false)
    private LocalDateTime creadoEn;

    public enum Metodo { TARJETA, TRANSFERENCIA, EFECTIVO, OTRO }
    public enum Estado { PENDIENTE, APROBADO, RECHAZADO, ANULADO }
}
