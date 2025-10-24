package com.example.reserva_aeropuerto.service.admin;

import com.example.reserva_aeropuerto.dto.admin.usuario.*;
import com.example.reserva_aeropuerto.entity.Rol;
import com.example.reserva_aeropuerto.entity.Usuario;
import com.example.reserva_aeropuerto.exception.BadRequestException;
import com.example.reserva_aeropuerto.exception.NotFoundException;
import com.example.reserva_aeropuerto.repository.RolRepository;
import com.example.reserva_aeropuerto.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminUsuarioService {

    private final UsuarioRepository usuarioRepo;
    private final RolRepository rolRepo;
    private final PasswordEncoder encoder;

    public List<UsuarioResponse> listar() {
        return usuarioRepo.findAll().stream().map(this::toDto).toList();
    }

    public UsuarioResponse obtener(Integer id) {
        Usuario u = usuarioRepo.findById(id).orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
        return toDto(u);
    }

    @Transactional
    public UsuarioResponse crear(UsuarioCreateRequest req) {
        if (usuarioRepo.existsByEmail(req.email()))
            throw new BadRequestException("El email ya está registrado");

        Usuario u = Usuario.builder()
                .nombre(req.nombre())
                .email(req.email())
                .passwordHash(encoder.encode(req.password()))
                .activo(Boolean.TRUE.equals(req.activo()))
                .build();

        // por defecto USER
        Rol rolUser = rolRepo.findByNombre("USER").orElseThrow(() -> new NotFoundException("Rol USER no existe"));
        u.getRoles().add(rolUser);

        usuarioRepo.save(u);
        return toDto(u);
    }

    @Transactional
    public UsuarioResponse actualizar(Integer id, UsuarioUpdateRequest req) {
        Usuario u = usuarioRepo.findById(id).orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
        u.setNombre(req.nombre());
        if (req.password() != null && !req.password().isBlank()) {
            u.setPasswordHash(encoder.encode(req.password()));
        }
        u.setActivo(Boolean.TRUE.equals(req.activo()));
        return toDto(u);
    }

    @Transactional
    public UsuarioResponse toggleActivo(Integer id, ToggleActivoRequest req) {
        Usuario u = usuarioRepo.findById(id).orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
        u.setActivo(Boolean.TRUE.equals(req.activo()));
        return toDto(u);
    }

    @Transactional
    public UsuarioResponse setRoles(Integer id, SetRolesRequest req) {
        Usuario u = usuarioRepo.findById(id).orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
        if (req.roles() == null || req.roles().isEmpty())
            throw new BadRequestException("Debe especificar al menos un rol");

        Set<Rol> nuevos = req.roles().stream()
                .map(nombre -> rolRepo.findByNombre(nombre)
                        .orElseThrow(() -> new NotFoundException("Rol no existe: " + nombre)))
                .collect(Collectors.toSet());

        u.setRoles(nuevos);
        return toDto(u);
    }

    private UsuarioResponse toDto(Usuario u) {
        Set<String> roles = u.getRoles().stream().map(Rol::getNombre).collect(Collectors.toSet());
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getActivo(), roles);
    }
}
