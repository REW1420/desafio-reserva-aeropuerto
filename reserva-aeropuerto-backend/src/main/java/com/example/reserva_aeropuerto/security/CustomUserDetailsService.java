// src/main/java/com/example/reserva_aeropuerto/security/CustomUserDetailsService.java
package com.example.reserva_aeropuerto.security;

import com.example.reserva_aeropuerto.entity.Usuario;
import com.example.reserva_aeropuerto.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario u = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + email));
        return new UserPrincipal(u);
    }
}
