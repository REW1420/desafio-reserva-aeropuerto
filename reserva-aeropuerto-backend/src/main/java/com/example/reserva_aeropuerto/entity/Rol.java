package com.example.reserva_aeropuerto.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "rol")
@Data @NoArgsConstructor @AllArgsConstructor
public class Rol {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rol")
    private Integer id;

    @Column(nullable = false, unique = true, length = 50)
    private String nombre; // ADMIN / USER
}
