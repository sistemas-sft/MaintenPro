
package com.t2.gestionmantenimiento.service;

import com.t2.gestionmantenimiento.model.Usuario;
import com.t2.gestionmantenimiento.repository.UsuarioRepository;
import com.t2.gestionmantenimiento.security.JwtService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private JwtService jwtService;

    private PasswordEncoder passwordEncoder;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        authService = new AuthService(
                usuarioRepository,
                passwordEncoder,
                jwtService
        );
    }

    @Test
    void registrarUsuarioCorrectamente() {

        String email = "nuevo@maintenpro.com";
        String tokenEsperado = "token-prueba";

        when(usuarioRepository.existsByEmail(email))
                .thenReturn(false);

        when(jwtService.generateToken(email))
                .thenReturn(tokenEsperado);

        String token = authService.registrar(
                "Usuario Prueba",
                email,
                "Password123"
        );

        assertEquals(tokenEsperado, token);

        verify(usuarioRepository).save(any(Usuario.class));
        verify(jwtService).generateToken(email);
    }

    @Test
    void rechazarRegistroConCorreoDuplicado() {

        String email = "existente@maintenpro.com";

        when(usuarioRepository.existsByEmail(email))
                .thenReturn(true);

        assertThrows(
                ConflictoException.class,
                () -> authService.registrar(
                        "Usuario Prueba",
                        email,
                        "Password123"
                )
        );

        verify(usuarioRepository, never())
                .save(any(Usuario.class));

        verify(jwtService, never())
                .generateToken(anyString());
    }

    @Test
    void almacenarContrasenaCodificada() {

        String email = "seguro@maintenpro.com";
        String password = "Password123";

        when(usuarioRepository.existsByEmail(email))
                .thenReturn(false);

        when(jwtService.generateToken(email))
                .thenReturn("token-prueba");

        authService.registrar(
                "Usuario Seguro",
                email,
                password
        );

        verify(usuarioRepository).save(argThat(usuario ->
                !usuario.getPassword().equals(password)
                && passwordEncoder.matches(
                        password,
                        usuario.getPassword()
                )
                && "USER".equals(usuario.getRol())
        ));
    }

    @Test
    void iniciarSesionCorrectamente() {

        String email = "usuario@maintenpro.com";
        String password = "Password123";

        Usuario usuario = new Usuario();
        usuario.setNombre("Usuario Prueba");
        usuario.setEmail(email);
        usuario.setPassword(
                passwordEncoder.encode(password)
        );
        usuario.setRol("USER");

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(jwtService.generateToken(email))
                .thenReturn("token-prueba");

        String token = authService.iniciarSesion(
                email,
                password
        );

        assertEquals("token-prueba", token);

        verify(jwtService).generateToken(email);
    }

    @Test
    void rechazarInicioSesionConContrasenaIncorrecta() {

        String email = "usuario@maintenpro.com";

        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setPassword(
                passwordEncoder.encode("PasswordCorrecta123")
        );

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        assertThrows(
                BadCredentialsException.class,
                () -> authService.iniciarSesion(
                        email,
                        "PasswordIncorrecta123"
                )
        );

        verify(jwtService, never())
                .generateToken(anyString());
    }

    @Test
    void rechazarInicioSesionDeUsuarioInexistente() {

        String email = "inexistente@maintenpro.com";

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        assertThrows(
                BadCredentialsException.class,
                () -> authService.iniciarSesion(
                        email,
                        "Password123"
                )
        );

        verify(jwtService, never())
                .generateToken(anyString());
    }
}
