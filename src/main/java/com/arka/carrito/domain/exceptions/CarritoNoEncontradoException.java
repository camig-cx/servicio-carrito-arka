package com.arka.carrito.domain.exceptions;

/**
 * Excepción lanzada cuando no se encuentra un carrito
 */
public class CarritoNoEncontradoException extends CarritoDomainException {
    
    public CarritoNoEncontradoException(Long carritoId) {
        super("Carrito no encontrado con ID: " + carritoId);
    }
    
    public CarritoNoEncontradoException(Long clienteId, String criterio) {
        super("Carrito no encontrado para el cliente ID: " + clienteId + " con criterio: " + criterio);
    }
}
