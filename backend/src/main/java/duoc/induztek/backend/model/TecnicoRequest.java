package duoc.induztek.backend.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Cuerpo para crear o editar un tecnico: { "nombre": "...", "email": "...", "clave": "..." }.
 * La clave no se valida aqui porque al editar es opcional (vacia = se mantiene la actual);
 * al crear la exige TecnicoService.
 */
public record TecnicoRequest(
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato valido") String email,
        String clave
) {
    public boolean traeClave() {
        return clave != null && !clave.isBlank();
    }
}
