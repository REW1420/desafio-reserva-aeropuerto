package com.example.reserva_aeropuerto.service;

import com.example.reserva_aeropuerto.dto.auth.*;
import com.example.reserva_aeropuerto.entity.Rol;
import com.example.reserva_aeropuerto.entity.Usuario;
import com.example.reserva_aeropuerto.exception.ApiException;
import com.example.reserva_aeropuerto.repository.RolRepository;
import com.example.reserva_aeropuerto.repository.UsuarioRepository;
import com.example.reserva_aeropuerto.security.JwtService;
import com.example.reserva_aeropuerto.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;

    // =====================================================
    // 🔹 REGISTRO
    // =====================================================
    public AuthResponse register(RegisterRequest req) {
        if (usuarioRepository.findByEmail(req.email()).isPresent()) {
            throw new ApiException("EMAIL_EXISTE", "El email ya está registrado", HttpStatus.BAD_REQUEST);
        }

        Rol rolUser = rolRepository.findByNombre("USER")
                .orElseGet(() -> rolRepository.save(new Rol(null, "USER")));

        Usuario u = Usuario.builder()
                .nombre(req.nombre())
                .email(req.email())
                .passwordHash(passwordEncoder.encode(req.password()))
                .activo(true)
                .roles(Set.of(rolUser))
                .build();

        usuarioRepository.save(u);

        var principal = new UserPrincipal(u);
        String token = generarToken(principal);

        return new AuthResponse(token, u.getEmail(), Set.of("USER"));
    }

    // =====================================================
    // 🔹 LOGIN
    // =====================================================
    public AuthResponse login(LoginRequest req) {
        try {
            authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.email(), req.password())
            );
        } catch (BadCredentialsException ex) {
            throw new ApiException("CREDENCIALES_INVALIDAS", "Email o contraseña incorrectos", HttpStatus.UNAUTHORIZED);
        }

        Usuario u = usuarioRepository.findByEmail(req.email())
                .orElseThrow(() -> new ApiException("NO_EXISTE", "Usuario no encontrado", HttpStatus.NOT_FOUND));

        if (!Boolean.TRUE.equals(u.getActivo())) {
            throw new ApiException("INACTIVO", "El usuario está inactivo", HttpStatus.FORBIDDEN);
        }

        var principal = new UserPrincipal(u);
        String token = generarToken(principal);

        var roles = principal.getAuthorities().stream()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .collect(java.util.stream.Collectors.toSet());

        return new AuthResponse(token, u.getEmail(), roles);
    }

    // =====================================================
    // 🔹 GENERAR TOKEN JWT
    // =====================================================
    private String generarToken(UserPrincipal principal) {
        return io.jsonwebtoken.Jwts.builder()
                .setSubject(principal.getUsername())
                .claim("roles", principal.getAuthorities().stream()
                        .map(a -> a.getAuthority().replace("ROLE_", ""))
                        .toList())
                .setIssuedAt(new java.util.Date())
                .setExpiration(new java.util.Date(System.currentTimeMillis() + 1000L * 60 * 60 * 8)) // 8h
                .signWith(jwtService.getKey()) // usa la misma clave del servicio JWT
                .compact();
    }
}
