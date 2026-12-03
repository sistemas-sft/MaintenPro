package com.t2.gestionmantenimiento.service;

import com.t2.gestionmantenimiento.model.Mantenimiento;
import com.t2.gestionmantenimiento.repository.MantenimientoRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MantenimientoService {

    private static final java.util.Set<String> CAMPOS_ORDENABLES =
            java.util.Set.of("id", "equipo", "fecha");

    private final MantenimientoRepository repository;

    public MantenimientoService(MantenimientoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<Mantenimiento> listar(int page, int size, String sortBy, String direction) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("La página o el tamaño no son válidos");
        }
        if (!CAMPOS_ORDENABLES.contains(sortBy)) {
            throw new IllegalArgumentException("El campo de ordenamiento no es válido");
        }

        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("La dirección de ordenamiento no es válida");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Mantenimiento buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Mantenimiento no encontrado"));
    }

    @Transactional
    public Mantenimiento crear(Mantenimiento mantenimiento) {
        mantenimiento.setId(null);
        return repository.save(mantenimiento);
    }

    @Transactional
    public Mantenimiento actualizar(Long id, Mantenimiento datos) {
        Mantenimiento existente = buscarPorId(id);
        existente.setEquipo(datos.getEquipo());
        existente.setTipoMantenimiento(datos.getTipoMantenimiento());
        existente.setDescripcion(datos.getDescripcion());
        existente.setFecha(datos.getFecha());
        existente.setResponsable(datos.getResponsable());
        existente.setEstado(datos.getEstado());
        return repository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new RecursoNoEncontradoException("Mantenimiento no encontrado");
        }
        repository.deleteById(id);
    }
}
