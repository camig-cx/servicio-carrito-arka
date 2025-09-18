package com.arka.carrito.domain.exceptions;

/**
 * Excepción base para errores del dominio del carrito
 */
public abstract class CarritoDomainException extends RuntimeException {
    
    protected CarritoDomainException(String message) {
        super(message);
    }
    
    protected CarritoDomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
