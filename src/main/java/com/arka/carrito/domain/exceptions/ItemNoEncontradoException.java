package com.arka.carrito.domain.exceptions;

/**
 * Excepción lanzada cuando no se encuentra un item en el carrito
 */
public class ItemNoEncontradoException extends CarritoDomainException {
    
    public ItemNoEncontradoException(Long itemId, Long carritoId) {
        super("Item con ID: " + itemId + " no encontrado en el carrito ID: " + carritoId);
    }
}
