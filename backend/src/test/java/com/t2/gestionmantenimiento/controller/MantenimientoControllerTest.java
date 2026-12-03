package com.t2.gestionmantenimiento.controller;

import com.t2.gestionmantenimiento.model.Mantenimiento;
import com.t2.gestionmantenimiento.service.MantenimientoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MantenimientoControllerTest {

    @Mock
    private MantenimientoService service;

    @InjectMocks
    private MantenimientoController controller;

    @Test
    void listarDevuelvePaginaDelServicio() {
        when(service.listar(0, 5, "id", "desc"))
                .thenReturn(new PageImpl<>(List.of(new Mantenimiento())));

        ResponseEntity<?> response = controller.listar(0, 5, "id", "desc");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(service).listar(0, 5, "id", "desc");
    }

    @Test
    void crearDevuelveCreated() {
        Mantenimiento body = new Mantenimiento();
        when(service.crear(body)).thenReturn(body);

        ResponseEntity<Mantenimiento> response = controller.crear(body);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(body, response.getBody());
    }

    @Test
    void buscarDevuelveRegistro() {
        Mantenimiento body = new Mantenimiento();
        when(service.buscarPorId(1L)).thenReturn(body);

        ResponseEntity<Mantenimiento> response = controller.buscarPorId(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(body, response.getBody());
    }

    @Test
    void actualizarDevuelveRegistroActualizado() {
        Mantenimiento body = new Mantenimiento();
        when(service.actualizar(1L, body)).thenReturn(body);

        ResponseEntity<Mantenimiento> response = controller.actualizar(1L, body);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(body, response.getBody());
    }

    @Test
    void eliminarDevuelveNoContent() {
        ResponseEntity<Void> response = controller.eliminar(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(service).eliminar(1L);
    }
}
