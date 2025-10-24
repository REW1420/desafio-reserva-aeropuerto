package com.example.reserva_aeropuerto.controller;

import com.example.reserva_aeropuerto.dto.auth.*;
import com.example.reserva_aeropuerto.security.UserPrincipal;
import com.example.reserva_aeropuerto.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest req) {
        return authService.register(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @GetMapping("/me")
    public MeResponse me(Authentication auth) {
        UserPrincipal up = (UserPrincipal) auth.getPrincipal();
        return new MeResponse(
                up.getId(),
                up.getUsername(), // puedes cambiar a nombre si lo añades a principal
                up.getUsername(),
                up.getAuthorities().stream().map(a->a.getAuthority().replace("ROLE_","")).collect(java.util.stream.Collectors.toSet()),
                up.isEnabled()
        );
    }
}
