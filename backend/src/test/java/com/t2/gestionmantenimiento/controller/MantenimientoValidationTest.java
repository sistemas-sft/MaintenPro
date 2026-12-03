
package com.t2.gestionmantenimiento.controller;

import com.t2.gestionmantenimiento.model.Usuario;
import com.t2.gestionmantenimiento.repository.UsuarioRepository;
import com.t2.gestionmantenimiento.security.JwtService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MantenimientoValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    private String obtenerToken() {

        String email = "validacion@maintenpro.com";

        Usuario usuario = new Usuario();
        usuario.setNombre("Usuario de validación");
        usuario.setEmail(email);
        usuario.setPassword("password-codificada");
        usuario.setRol("USER");

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        return jwtService.generateToken(email);
    }

    @Test
    void rechazarEquipoVacio() throws Exception {

        String token = obtenerToken();

        String json = """
                {
                    "equipo": "",
                    "tipoMantenimiento": "Preventivo",
                    "descripcion": "Revisión general",
                    "fecha": "2026-11-12",
                    "responsable": "Carlos Perez",
                    "estado": "Pendiente"
                }
                """;

        mockMvc.perform(post("/api/mantenimientos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rechazarTipoMantenimientoInvalido() throws Exception {

        String token = obtenerToken();

        String json = """
                {
                    "equipo": "Compresora",
                    "tipoMantenimiento": "Inspección",
                    "descripcion": "Revisión general",
                    "fecha": "2026-11-12",
                    "responsable": "Carlos Perez",
                    "estado": "Pendiente"
                }
                """;

        mockMvc.perform(post("/api/mantenimientos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rechazarEstadoInvalido() throws Exception {

        String token = obtenerToken();

        String json = """
                {
                    "equipo": "Compresora",
                    "tipoMantenimiento": "Preventivo",
                    "descripcion": "Revisión general",
                    "fecha": "2026-11-12",
                    "responsable": "Carlos Perez",
                    "estado": "En espera"
                }
                """;

        mockMvc.perform(post("/api/mantenimientos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rechazarFechaNula() throws Exception {

        String token = obtenerToken();

        String json = """
                {
                    "equipo": "Compresora",
                    "tipoMantenimiento": "Preventivo",
                    "descripcion": "Revisión general",
                    "fecha": null,
                    "responsable": "Carlos Perez",
                    "estado": "Pendiente"
                }
                """;

        mockMvc.perform(post("/api/mantenimientos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rechazarPaginacionInvalida() throws Exception {

        String token = obtenerToken();

        mockMvc.perform(get("/api/mantenimientos")
                        .header("Authorization", "Bearer " + token)
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void aceptarPaginacionCorrecta() throws Exception {

        String token = obtenerToken();

        mockMvc.perform(get("/api/mantenimientos")
                        .header("Authorization", "Bearer " + token)
                        .param("page", "0")
                        .param("size", "5")
                        .param("sortBy", "id")
                        .param("direction", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").exists())
                .andExpect(jsonPath("$.totalElements").exists());
    }
}