package com.example.reserva_aeropuerto.service;

import com.example.reserva_aeropuerto.exception.NotFoundException;
import com.example.reserva_aeropuerto.entity.Rol;
import com.example.reserva_aeropuerto.repository.RolRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RolService {

    private final RolRepository rolRepository;

    public RolService(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    /** Convierte Long->Integer cuidando overflow y nulos */
    private Integer toInt(Long v, String field) {
        if (v == null) throw new IllegalArgumentException(field + " no puede ser nulo");
        try { return Math.toIntExact(v); }
        catch (ArithmeticException ex) {
            throw new IllegalArgumentException(field + " sobrepasa el rango de Integer");
        }
    }

    @Transactional(readOnly = true)
    public List<Rol> listar() {
        return rolRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Rol obtener(Long id) {
        Integer i = toInt(id, "id");
        return rolRepository.findById(i)
                .orElseThrow(() -> new NotFoundException("Rol no encontrado con id: " + i));
    }

    public Rol crear(Rol rol) {
        // id autogenerado (Integer)
        return rolRepository.save(rol);
    }

    public Rol actualizar(Long id, Rol cambios) {
        Integer i = toInt(id, "id");
        Rol db = rolRepository.findById(i)
                .orElseThrow(() -> new NotFoundException("Rol no encontrado con id: " + i));
        if (cambios.getNombre() != null && !cambios.getNombre().isBlank()) {
            db.setNombre(cambios.getNombre().trim());
        }
        return rolRepository.save(db);
    }

    public void eliminar(Long id) {
        Integer i = toInt(id, "id");
        Rol db = rolRepository.findById(i)
                .orElseThrow(() -> new NotFoundException("Rol no encontrado con id: " + i));
        rolRepository.delete(db);
    }
}
