package com.ticket.service.demo.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Manejador global de excepciones para la API REST.
 * Convierte las excepciones de negocio en respuestas HTTP estructuradas y consistentes.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Asiento ya tiene ticket emitido en BD (intento de doble venta). */
    @ExceptionHandler(SeatAlreadyPurchasedException.class)
    public ResponseEntity<Map<String, Object>> handleSeatAlreadyPurchased(SeatAlreadyPurchasedException ex) {
        return buildResponse(HttpStatus.CONFLICT, "Asiento Ya Comprado", ex.getMessage());
    }

    /** Asiento ya está bloqueado en Redis por otro usuario. */
    @ExceptionHandler(SeatAlreadyLockedException.class)
    public ResponseEntity<Map<String, Object>> handleSeatAlreadyLocked(SeatAlreadyLockedException ex) {
        return buildResponse(HttpStatus.CONFLICT, "Asiento Ya Bloqueado", ex.getMessage());
    }

    /** Bloqueo en Redis no válido o expirado al intentar comprar. */
    @ExceptionHandler(InvalidSeatLockException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidSeatLock(InvalidSeatLockException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Bloqueo Inválido o Expirado", ex.getMessage());
    }

    /** Errores de validación de Bean Validation (@Valid en DTOs). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(MethodArgumentNotValidException ex) {
        String errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return buildResponse(HttpStatus.BAD_REQUEST, "Error de Validación", errors);
    }

    /** Captura genérica para cualquier ServiceException no manejada específicamente. */
    @ExceptionHandler(ServiceException.class)
    public ResponseEntity<Map<String, Object>> handleServiceException(ServiceException ex) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Error de Servicio", ex.getMessage());
    }

    /** Captura genérica para RuntimeException. */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Error Interno", ex.getMessage());
    }

    // ─── Método de apoyo ──────────────────────────────────────────────────────

    /**
     * Construye el cuerpo de respuesta de error con estructura uniforme.
     *
     * @param status  Código HTTP de respuesta.
     * @param error   Nombre descriptivo del error.
     * @param message Mensaje de detalle del error.
     */
    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String error, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", error);
        body.put("message", message);
        return new ResponseEntity<>(body, status);
    }
}
