package com.example.reserva_aeropuerto.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity @Table(name = "pasajero",
        uniqueConstraints = @UniqueConstraint(name="uk_pasajero_pasaporte", columnNames="pasaporte"))
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Pasajero {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="nombre_completo", nullable = false, length = 150)
    private String nombreCompleto;

    @Column(name="fecha_nacimiento", nullable = false)
    private LocalDate fechaNacimiento;

    @Column(nullable = false, length = 30)
    private String pasaporte;

    @Column(name="preferencia_asiento", length = 10)
    private String preferenciaAsiento;
}
