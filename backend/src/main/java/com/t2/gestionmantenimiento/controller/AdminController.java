package com.t2.gestionmantenimiento.controller;

import com.t2.gestionmantenimiento.dto.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Administración", description = "Operaciones exclusivas del rol ADMIN")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    @GetMapping("/prueba")
    @Operation(summary = "Comprobar acceso administrativo")
    @ApiResponse(responseCode = "200", description = "Acceso autorizado", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "401", description = "Falta el token o no es válido",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "403", description = "El usuario no tiene rol ADMIN",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<String> pruebaAccesoAdmin() {
        return ResponseEntity.ok(
            "Acceso administrativo autorizado correctamente."
        );
    }
}