package duoc.induztek.backend.model;

import jakarta.validation.constraints.NotBlank;

/** Cuerpo de la peticion de login: { "email": "...", "clave": "..." } (mismos nombres que en Android). */
public record LoginRequest(
        @NotBlank String email,
        @NotBlank String clave
) {}
