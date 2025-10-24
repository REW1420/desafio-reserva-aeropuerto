package com.example.reserva_aeropuerto.controller;

import com.example.reserva_aeropuerto.dto.admin.usuario.ToggleActivoRequest;
import com.example.reserva_aeropuerto.dto.usuario.UsuarioResponse;
import com.example.reserva_aeropuerto.security.UserPrincipal;
import com.example.reserva_aeropuerto.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService service;

    // Ejemplo: datos del usuario logueado
    @GetMapping("/me")
    public UsuarioResponse me(Authentication auth) {
        var up = (UserPrincipal) auth.getPrincipal();
        return service.getById(up.getId());
    }

    // *** IMPORTANTE ***
    // Este endpoint YA NO usa /admin/... para no chocar con AdminUsuarioController
    @PatchMapping("/{id}/activo")
    @PreAuthorize("hasRole('ADMIN')")
    public void toggle(@PathVariable Integer id, @Valid @RequestBody ToggleActivoRequest req) {
        service.toggleActivo(id, req.activo());
    }

    // agrega aquí tus otros endpoints no-admin (crear, actualizar perfil, etc.)
}
