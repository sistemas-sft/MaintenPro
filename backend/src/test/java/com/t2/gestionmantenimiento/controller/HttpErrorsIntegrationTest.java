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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class HttpErrorsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    private String bearer() {
        Usuario usuario = new Usuario();
        usuario.setEmail("errores.test@maintenpro.com");
        usuario.setPassword("password-codificada");
        usuario.setRol("USER");
        when(usuarioRepository.findByEmail(usuario.getEmail()))
                .thenReturn(Optional.of(usuario));
        return "Bearer " + jwtService.generateToken(usuario.getEmail());
    }

    @Test
    void rutaInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/api/no-existe").header("Authorization", bearer()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void metodoNoPermitidoDevuelve405() throws Exception {
        mockMvc.perform(patch("/api/mantenimientos/1").header("Authorization", bearer()))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void tipoDeContenidoNoSoportadoDevuelve415() throws Exception {
        mockMvc.perform(post("/api/mantenimientos")
                        .header("Authorization", bearer())
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("texto"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void openApiDocumentaLosCodigosDeRespuesta() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(jsonPath("$.paths['/api/auth/register'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/auth/register'].post.responses['409']").exists())
                .andExpect(jsonPath("$.paths['/api/auth/login'].post.responses['401']").exists())
                .andExpect(jsonPath("$.paths['/api/mantenimientos'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/mantenimientos/{id}'].get.responses['404']").exists())
                .andExpect(jsonPath("$.paths['/api/mantenimientos/{id}'].delete.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/api/admin/prueba'].get.responses['403']").exists());
    }
}
