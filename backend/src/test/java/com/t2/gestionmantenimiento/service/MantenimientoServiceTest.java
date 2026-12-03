package com.t2.gestionmantenimiento.service;

import com.t2.gestionmantenimiento.model.Mantenimiento;
import com.t2.gestionmantenimiento.repository.MantenimientoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MantenimientoServiceTest {

    @Mock
    private MantenimientoRepository repository;

    @InjectMocks
    private MantenimientoService service;

    private Mantenimiento maintenance;

    @BeforeEach
    void setUp() {
        maintenance = new Mantenimiento();
        maintenance.setId(1L);
        maintenance.setEquipo("Compresora industrial");
        maintenance.setTipoMantenimiento("Preventivo");
        maintenance.setDescripcion("Revisión general");
        maintenance.setFecha(LocalDate.of(2026, 11, 12));
        maintenance.setResponsable("Carlos Perez");
        maintenance.setEstado("Pendiente");
    }

    @Test
    void listaConPaginacion() {
        when(repository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(maintenance)));
        assertEquals(1, service.listar(0, 5, "id", "desc").getTotalElements());
        verify(repository).findAll(any(Pageable.class));
    }

    @Test
    void rechazaPaginaInvalidaAntesDeConsultar() {
        assertThrows(IllegalArgumentException.class,
                () -> service.listar(-1, 5, "id", "desc"));
        verifyNoInteractions(repository);
    }

    @Test
    void rechazaCampoDeOrdenamientoNoPermitido() {
        assertThrows(IllegalArgumentException.class,
                () -> service.listar(0, 5, "password", "asc"));
        verifyNoInteractions(repository);
    }

    @Test
    void buscarRegistroExistente() {
        when(repository.findById(1L)).thenReturn(Optional.of(maintenance));
        assertSame(maintenance, service.buscarPorId(1L));
    }

    @Test
    void buscarRegistroInexistente() {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> service.buscarPorId(9L));
    }

    @Test
    void crearLimpiaIdEnviadoPorCliente() {
        when(repository.save(maintenance)).thenReturn(maintenance);
        service.crear(maintenance);
        assertNull(maintenance.getId());
        verify(repository).save(maintenance);
    }

    @Test
    void actualizaCamposDelRegistro() {
        Mantenimiento input = new Mantenimiento();
        input.setEquipo("Compresora actualizada");
        input.setTipoMantenimiento("Correctivo");
        input.setDescripcion("Reparación");
        input.setFecha(LocalDate.of(2026, 11, 13));
        input.setResponsable("Pedro Garcia");
        input.setEstado("En proceso");
        when(repository.findById(1L)).thenReturn(Optional.of(maintenance));
        when(repository.save(maintenance)).thenReturn(maintenance);

        Mantenimiento result = service.actualizar(1L, input);

        assertEquals("Compresora actualizada", result.getEquipo());
        assertEquals("Correctivo", result.getTipoMantenimiento());
        verify(repository).save(maintenance);
    }

    @Test
    void eliminarSoloSiExiste() {
        when(repository.existsById(1L)).thenReturn(true);
        service.eliminar(1L);
        verify(repository).deleteById(1L);

        when(repository.existsById(9L)).thenReturn(false);
        assertThrows(RecursoNoEncontradoException.class, () -> service.eliminar(9L));
        verify(repository, never()).deleteById(9L);
    }
}
