package com.example.reserva_aeropuerto.controller.admin;

import com.example.reserva_aeropuerto.dto.admin.usuario.*;
import com.example.reserva_aeropuerto.entity.Rol;
import com.example.reserva_aeropuerto.entity.Usuario;
import com.example.reserva_aeropuerto.repository.RolRepository;
import com.example.reserva_aeropuerto.repository.UsuarioRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/usuarios")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminUsuarioController {
    private final UsuarioRepository usuarioRepo;
    private final RolRepository rolRepo;
    private final PasswordEncoder encoder;

    @GetMapping
    public Page<UsuarioResponse> list(@RequestParam(defaultValue="0") int page,
                                      @RequestParam(defaultValue="10") int size){
        return usuarioRepo.findAll(PageRequest.of(page,size, Sort.by("id").descending()))
                .map(u -> new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getActivo(),
                        u.getRoles().stream().map(Rol::getNombre).collect(Collectors.toSet())));
    }

    @PostMapping
    public UsuarioResponse create(@Valid @RequestBody UsuarioCreateRequest req){
        if (usuarioRepo.existsByEmail(req.email())) throw new RuntimeException("Email ya registrado");
        var u = new Usuario();
        u.setNombre(req.nombre());
        u.setEmail(req.email());
        u.setPasswordHash(encoder.encode(req.password()));
        u.setActivo(req.activo());
        if (req.roles()!=null && !req.roles().isEmpty()){
            Set<Rol> roles = req.roles().stream()
                    .map(n -> rolRepo.findByNombre(n).orElseThrow(() -> new RuntimeException("Rol no existe: "+n)))
                    .collect(Collectors.toSet());
            u.setRoles(roles);
        }
        usuarioRepo.save(u);
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getActivo(),
                u.getRoles().stream().map(Rol::getNombre).collect(Collectors.toSet()));
    }

    @PutMapping("/{id}")
    public UsuarioResponse update(@PathVariable Integer id, @Valid @RequestBody UsuarioUpdateRequest req){
        var u = usuarioRepo.findById(id).orElseThrow(() -> new RuntimeException("Usuario no existe"));
        u.setNombre(req.nombre());
        u.setActivo(req.activo());
        if (req.roles()!=null){
            Set<Rol> roles = req.roles().stream()
                    .map(n -> rolRepo.findByNombre(n).orElseThrow(() -> new RuntimeException("Rol no existe: "+n)))
                    .collect(Collectors.toSet());
            u.setRoles(roles);
        }
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getActivo(),
                u.getRoles().stream().map(Rol::getNombre).collect(Collectors.toSet()));
    }

    @PatchMapping("/{id}/activo")
    public UsuarioResponse toggle(@PathVariable Integer id, @Valid @RequestBody ToggleActivoRequest req){
        var u = usuarioRepo.findById(id).orElseThrow(() -> new RuntimeException("Usuario no existe"));
        u.setActivo(req.activo());
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getActivo(),
                u.getRoles().stream().map(Rol::getNombre).collect(Collectors.toSet()));
    }

    @PatchMapping("/{id}/roles")
    public UsuarioResponse setRoles(@PathVariable Integer id, @Valid @RequestBody SetRolesRequest req){
        var u = usuarioRepo.findById(id).orElseThrow(() -> new RuntimeException("Usuario no existe"));
        Set<Rol> roles = req.roles().stream()
                .map(n -> rolRepo.findByNombre(n).orElseThrow(() -> new RuntimeException("Rol no existe: "+n)))
                .collect(Collectors.toSet());
        u.setRoles(roles);
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getActivo(),
                u.getRoles().stream().map(Rol::getNombre).collect(Collectors.toSet()));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id){
        usuarioRepo.deleteById(id);
    }
}
