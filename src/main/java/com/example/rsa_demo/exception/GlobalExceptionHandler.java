package com.example.rsa_demo.exception;

import com.example.rsa_demo.dto.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

/**
 * Manejador global de excepciones.
 *
 * Intercepta todas las excepciones lanzadas por cualquier controller
 * y las convierte en un ErrorResponse con formato consistente.
 * Los controllers quedan completamente limpios de lógica de error.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Maneja ResponseStatusException (404, 500, etc.) lanzadas desde el servicio.
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatus(ResponseStatusException ex) {
        ErrorResponse body = new ErrorResponse(
                ex.getStatusCode().value(),
                ex.getReason()
        );
        return ResponseEntity.status(ex.getStatusCode()).body(body);
    }

    /**
     * Fallback para cualquier excepción no controlada.
     * Devuelve siempre HTTP 500 con el mensaje de la excepción.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        ErrorResponse body = new ErrorResponse(500, "Error interno: " + ex.getMessage());
        return ResponseEntity.internalServerError().body(body);
    }
}
