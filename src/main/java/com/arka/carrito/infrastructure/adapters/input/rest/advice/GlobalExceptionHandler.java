package com.arka.carrito.infrastructure.adapters.input.rest.advice;

import com.arka.carrito.domain.exceptions.CarritoNoEncontradoException;
import com.arka.carrito.domain.exceptions.ItemNoEncontradoException;
import com.arka.carrito.domain.exceptions.ProductoNoDisponibleException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Manejador global de excepciones para el servicio de carrito
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(CarritoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> handleCarritoNoEncontrado(CarritoNoEncontradoException ex) {
        log.warn("Carrito no encontrado: {}", ex.getMessage());
        
        ErrorResponse error = new ErrorResponse(
            "CARRITO_NO_ENCONTRADO",
            ex.getMessage(),
            LocalDateTime.now()
        );
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(ItemNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> handleItemNoEncontrado(ItemNoEncontradoException ex) {
        log.warn("Item no encontrado: {}", ex.getMessage());
        
        ErrorResponse error = new ErrorResponse(
            "ITEM_NO_ENCONTRADO",
            ex.getMessage(),
            LocalDateTime.now()
        );
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(ProductoNoDisponibleException.class)
    public ResponseEntity<ErrorResponse> handleProductoNoDisponible(ProductoNoDisponibleException ex) {
        log.warn("Producto no disponible: {}", ex.getMessage());
        
        ErrorResponse error = new ErrorResponse(
            "PRODUCTO_NO_DISPONIBLE",
            ex.getMessage(),
            LocalDateTime.now()
        );
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("Argumento inválido: {}", ex.getMessage());
        
        ErrorResponse error = new ErrorResponse(
            "ARGUMENTO_INVALIDO",
            ex.getMessage(),
            LocalDateTime.now()
        );
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ValidationErrorResponse validationError = new ValidationErrorResponse(
            "VALIDATION_ERROR",
            "Error de validación en los datos de entrada",
            errors,
            LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(validationError);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        log.error("Error interno del servidor: ", ex);
        
        ErrorResponse error = new ErrorResponse(
            "INTERNAL_SERVER_ERROR",
            "Ha ocurrido un error interno del servidor",
            LocalDateTime.now()
        );
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    /**
     * Clase para respuestas de error estándar
     */
    public static class ErrorResponse {
        private String codigo;
        private String mensaje;
        private LocalDateTime timestamp;

        public ErrorResponse(String codigo, String mensaje, LocalDateTime timestamp) {
            this.codigo = codigo;
            this.mensaje = mensaje;
            this.timestamp = timestamp;
        }

        // Getters
        public String getCodigo() { return codigo; }
        public String getMensaje() { return mensaje; }
        public LocalDateTime getTimestamp() { return timestamp; }
    }

    /**
     * Clase para respuestas de error de validación
     */
    public static class ValidationErrorResponse extends ErrorResponse {
        private Map<String, String> erroresCampo;

        public ValidationErrorResponse(String codigo, String mensaje, Map<String, String> erroresCampo, LocalDateTime timestamp) {
            super(codigo, mensaje, timestamp);
            this.erroresCampo = erroresCampo;
        }

        public Map<String, String> getErroresCampo() { return erroresCampo; }
    }
}
