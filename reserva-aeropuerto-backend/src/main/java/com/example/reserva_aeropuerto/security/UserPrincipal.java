// src/main/java/com/example/reserva_aeropuerto/security/UserPrincipal.java
package com.example.reserva_aeropuerto.security;

import com.example.reserva_aeropuerto.entity.Rol;
import com.example.reserva_aeropuerto.entity.Usuario;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.*;
import java.util.stream.Collectors;

@Getter
public class UserPrincipal implements UserDetails {

    private final Integer id;
    private final String email;
    private final String password; // ← vendrá de usuario.passwordHash
    private final boolean activo;
    private final Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(Integer id, String email, String password,
                         boolean activo,
                         Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.activo = activo;
        this.authorities = authorities;
    }

    // Constructor práctico desde tu entidad
    public UserPrincipal(Usuario u) {
        this.id = u.getId();
        this.email = u.getEmail();
        this.password = u.getPasswordHash(); // ← usa tu campo real
        this.activo = Boolean.TRUE.equals(u.getActivo());
        this.authorities = Optional.ofNullable(u.getRoles())
                .orElseGet(Collections::emptySet)
                .stream()
                .map(Rol::getNombre)
                .filter(Objects::nonNull)
                .map(nombre -> nombre.startsWith("ROLE_") ? nombre : "ROLE_" + nombre)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toUnmodifiableList());
    }

    // UserDetails
    @Override public String getUsername() { return email; }
    @Override public String getPassword() { return password; }
    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return activo; }
}
