
package com.t2.gestionmantenimiento.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.t2.gestionmantenimiento.model.Usuario;
import com.t2.gestionmantenimiento.repository.UsuarioRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    private final String emailUser = "usuario.test@maintenpro.com";
    private final String emailAdmin = "admin.test@maintenpro.com";

    private String generarToken(String email, String rol) {

        Usuario usuario = new Usuario();
        usuario.setNombre("Usuario de prueba");
        usuario.setEmail(email);
        usuario.setPassword("password-codificada");
        usuario.setRol(rol);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        return jwtService.generateToken(email);
    }

    @Test
    void rechazarAccesoSinToken() throws Exception {

        mockMvc.perform(get("/api/mantenimientos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void permitirAccesoConTokenValido() throws Exception {

        String token = generarToken(emailUser, "USER");

        mockMvc.perform(get("/api/mantenimientos")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void rechazarAccesoAdminParaUsuarioNormal() throws Exception {

        String token = generarToken(emailUser, "USER");

        mockMvc.perform(get("/api/admin/prueba")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void permitirAccesoAdminParaUsuarioAdministrador() throws Exception {

        String token = generarToken(emailAdmin, "ADMIN");

        mockMvc.perform(get("/api/admin/prueba")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void documentacionOpenApiEsPublicaYDescribeBearerJwt() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme")
                        .value("bearer"))
                .andExpect(jsonPath("$.paths['/api/mantenimientos'].get").exists());
    }
}
