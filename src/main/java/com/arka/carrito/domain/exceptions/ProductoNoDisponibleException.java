package com.arka.carrito.domain.exceptions;

/**
 * Excepción lanzada cuando un producto no está disponible
 */
public class ProductoNoDisponibleException extends CarritoDomainException {
    
    public ProductoNoDisponibleException(Long productoId) {
        super("El producto con ID: " + productoId + " no está disponible");
    }
    
    public ProductoNoDisponibleException(Long productoId, String razon) {
        super("El producto con ID: " + productoId + " no está disponible. Razón: " + razon);
    }
}
