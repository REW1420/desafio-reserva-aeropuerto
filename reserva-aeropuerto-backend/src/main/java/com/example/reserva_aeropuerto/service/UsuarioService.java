package com.example.reserva_aeropuerto.service;

import com.example.reserva_aeropuerto.entity.Usuario;
import com.example.reserva_aeropuerto.exception.NotFoundException;
import com.example.reserva_aeropuerto.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    // ====== DTO para el FRONT de usuario (/usuarios/me) ======
    @Transactional(readOnly = true)
    public com.example.reserva_aeropuerto.dto.usuario.UsuarioResponse getById(Integer id) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario no existe"));
        return toUserDto(u);
    }

    // ====== DTO para el panel ADMIN (si lo usas en AdminUsuarioController) ======
    @Transactional(readOnly = true)
    public com.example.reserva_aeropuerto.dto.admin.usuario.UsuarioResponse getAdminById(Integer id) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario no existe"));
        return toAdminDto(u);
    }

    @Transactional
    public void toggleActivo(Integer id, boolean activo) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario no existe"));
        u.setActivo(activo);
        usuarioRepository.save(u);
    }

    // ---------- Mappers ----------
    private com.example.reserva_aeropuerto.dto.usuario.UsuarioResponse toUserDto(Usuario u) {
        Set<String> roles = (u.getRoles() == null)
                ? Set.of()
                : u.getRoles().stream().map(r -> r.getNombre()).collect(Collectors.toSet());

        return new com.example.reserva_aeropuerto.dto.usuario.UsuarioResponse(
                u.getId(),
                u.getNombre(),
                u.getEmail(),
                u.getActivo(),
                roles
        );
    }

    private com.example.reserva_aeropuerto.dto.admin.usuario.UsuarioResponse toAdminDto(Usuario u) {
        Set<String> roles = (u.getRoles() == null)
                ? Set.of()
                : u.getRoles().stream().map(r -> r.getNombre()).collect(Collectors.toSet());

        return new com.example.reserva_aeropuerto.dto.admin.usuario.UsuarioResponse(
                u.getId(),
                u.getNombre(),
                u.getEmail(),
                u.getActivo(),
                roles
        );
    }
}
