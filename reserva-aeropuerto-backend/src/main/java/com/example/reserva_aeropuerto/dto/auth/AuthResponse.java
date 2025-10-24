package com.example.reserva_aeropuerto.dto.auth;

import java.util.Set;

// O usa 'record' si prefieres
public class AuthResponse {
    private final String token;
    private final String email;
    private final Set<String> roles;

    public AuthResponse(String token, String email, Set<String> roles) {
        this.token = token;
        this.email = email;
        this.roles = roles;
    }

    public String getToken() { return token; }
    public String getEmail() { return email; }
    public Set<String> getRoles() { return roles; }
}
