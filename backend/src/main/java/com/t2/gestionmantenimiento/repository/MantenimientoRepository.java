package com.t2.gestionmantenimiento.repository;

import com.t2.gestionmantenimiento.model.Mantenimiento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MantenimientoRepository
        extends JpaRepository<Mantenimiento, Long> {
}
