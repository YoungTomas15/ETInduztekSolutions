package duoc.induztek.backend.exception;

/** Se traduce a HTTP 400 (reglas que no cubren las anotaciones de validacion). */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) { super(message); }
}
