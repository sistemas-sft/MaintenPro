package com.t2.gestionmantenimiento.controller;

import com.t2.gestionmantenimiento.dto.ApiError;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import com.t2.gestionmantenimiento.model.Mantenimiento;
import com.t2.gestionmantenimiento.dto.PageResponse;
import com.t2.gestionmantenimiento.service.MantenimientoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mantenimientos")
@Tag(
    name = "Gestión de mantenimientos",
    description = "Operaciones para registrar, consultar, actualizar y eliminar mantenimientos."
)
@SecurityRequirement(name = "bearerAuth")
public class MantenimientoController {

    private final MantenimientoService service;

    public MantenimientoController(MantenimientoService service) {
        this.service = service;
    }

    @GetMapping
    @ApiResponse(responseCode = "200", description = "Página de mantenimientos", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Solicitud o datos inválidos",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "401", description = "Falta el token o no es válido",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "500", description = "Error interno",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @Operation(
        summary = "Listar mantenimientos",
        description = "Consulta los mantenimientos registrados mediante paginación y ordenamiento."
    )
    public ResponseEntity<PageResponse<Mantenimiento>> listar(
            @Parameter(description = "Número de página (inicia en 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Cantidad de registros por página (máximo 100)")
            @RequestParam(defaultValue = "5") int size,
            @Parameter(description = "Campo para ordenar: id, equipo o fecha")
            @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Dirección del ordenamiento: asc o desc")
            @RequestParam(defaultValue = "desc") String direction) {
        return ResponseEntity.ok(PageResponse.from(
                service.listar(page, size, sortBy, direction)));
    }

    @GetMapping("/{id}")
    @ApiResponse(responseCode = "200", description = "Mantenimiento encontrado", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Solicitud o datos inválidos",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "401", description = "Falta el token o no es válido",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Mantenimiento no encontrado",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "500", description = "Error interno",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @Operation(summary = "Buscar mantenimiento por ID")
    public ResponseEntity<Mantenimiento> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    @ApiResponse(responseCode = "201", description = "Mantenimiento registrado", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Solicitud o datos inválidos",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "401", description = "Falta el token o no es válido",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "500", description = "Error interno",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @Operation(summary = "Registrar mantenimiento")
    public ResponseEntity<Mantenimiento> crear(@Valid @RequestBody Mantenimiento mantenimiento) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(mantenimiento));
    }

    @PutMapping("/{id}")
    @ApiResponse(responseCode = "200", description = "Mantenimiento actualizado", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Solicitud o datos inválidos",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "401", description = "Falta el token o no es válido",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Mantenimiento no encontrado",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "500", description = "Error interno",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @Operation(summary = "Actualizar mantenimiento")
    public ResponseEntity<Mantenimiento> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Mantenimiento datos) {
        return ResponseEntity.ok(service.actualizar(id, datos));
    }

    @DeleteMapping("/{id}")
    @ApiResponse(responseCode = "204", description = "Mantenimiento eliminado", content = @Content)
    @ApiResponse(responseCode = "400", description = "Solicitud o datos inválidos",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "401", description = "Falta el token o no es válido",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Mantenimiento no encontrado",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "500", description = "Error interno",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @Operation(summary = "Eliminar mantenimiento")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
