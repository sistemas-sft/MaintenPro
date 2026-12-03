
package com.t2.gestionmantenimiento.service;

import com.t2.gestionmantenimiento.model.Usuario;
import com.t2.gestionmantenimiento.repository.UsuarioRepository;
import com.t2.gestionmantenimiento.security.JwtService;
import com.t2.gestionmantenimiento.service.ConflictoException;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public String registrar(String nombre, String email, String password) {

        if (usuarioRepository.existsByEmail(email)) {
            throw new ConflictoException(
                    "El correo ya está registrado"
            );
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRol("USER");

        usuarioRepository.save(usuario);

        return jwtService.generateToken(usuario.getEmail());
    }

    public String iniciarSesion(String email, String password) {

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Credenciales incorrectas"
                        )
                );

        if (!passwordEncoder.matches(
                password,
                usuario.getPassword())) {

            throw new BadCredentialsException(
                    "Credenciales incorrectas"
            );
        }

        return jwtService.generateToken(usuario.getEmail());
    }
}
