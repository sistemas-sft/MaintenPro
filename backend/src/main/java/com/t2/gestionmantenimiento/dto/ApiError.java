package com.t2.gestionmantenimiento.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Cuerpo de las respuestas de error")
public record ApiError(
        @Schema(example = "Descripción del error") String mensaje) {
}
