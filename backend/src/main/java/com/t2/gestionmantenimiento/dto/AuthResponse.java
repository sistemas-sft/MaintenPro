
package com.t2.gestionmantenimiento.dto;

public record AuthResponse(
    String token,
    String tipo,
    String email
) {}
