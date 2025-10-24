package com.example.reserva_aeropuerto.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity @Table(name = "usuario",
        uniqueConstraints = @UniqueConstraint(name="uk_usuario_email", columnNames="email"))
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, length = 250, unique = true)
    private String email;

    // En DB la columna se llama 'password'
    @Column(name = "password_hash", nullable = false, length = 150)
    private String passwordHash;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "creado_en", updatable = false, insertable = false)
    private LocalDateTime creadoEn;

    @Column(name = "actualizado_en", insertable = false)
    private LocalDateTime actualizadoEn;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "usuario_rol",
            joinColumns = @JoinColumn(name = "id_usuario", foreignKey = @ForeignKey(name="fk_ur_usuario")),
            inverseJoinColumns = @JoinColumn(name = "id_rol", foreignKey = @ForeignKey(name="fk_ur_rol")))
    @Builder.Default
    private Set<Rol> roles = new HashSet<>();
}
