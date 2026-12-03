
package com.t2.gestionmantenimiento.controller;

import com.t2.gestionmantenimiento.dto.ApiError;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import com.t2.gestionmantenimiento.dto.AuthResponse;
import com.t2.gestionmantenimiento.dto.LoginRequest;
import com.t2.gestionmantenimiento.dto.RegisterRequest;
import com.t2.gestionmantenimiento.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Registro e inicio de sesión de usuarios")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ApiResponse(responseCode = "201", description = "Usuario registrado", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Solicitud o datos inválidos",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "El correo ya está registrado",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "500", description = "Error interno",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @Operation(
        summary = "Registrar usuario",
        description = "Registra un nuevo usuario y devuelve su token JWT."
    )
    public ResponseEntity<AuthResponse> registrar(
            @Valid @RequestBody RegisterRequest request) {

        String token = authService.registrar(
                request.nombre(),
                request.email(),
                request.password()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthResponse(token, "Bearer", request.email()));
    }

    @PostMapping("/login")
    @ApiResponse(responseCode = "200", description = "Autenticación correcta", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Solicitud o datos inválidos",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "401", description = "Credenciales incorrectas",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "500", description = "Error interno",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @Operation(
        summary = "Iniciar sesión",
        description = "Autentica al usuario y devuelve su token JWT."
    )
    public ResponseEntity<AuthResponse> iniciarSesion(
            @Valid @RequestBody LoginRequest request) {

        String token = authService.iniciarSesion(
                request.email(),
                request.password()
        );

        return ResponseEntity.ok(
                new AuthResponse(token, "Bearer", request.email())
        );
    }
}