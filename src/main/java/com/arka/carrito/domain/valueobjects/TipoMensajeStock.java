package com.arka.carrito.domain.valueobjects;

/**
 * Tipos de mensajes relacionados con stock
 */
public enum TipoMensajeStock {
    STOCK_DISPONIBLE("Stock disponible"),
    STOCK_LIMITADO("Stock limitado - cantidad ajustada"),
    SIN_STOCK("Sin stock disponible"),
    STOCK_LIBERADO("Stock liberado"),
    STOCK_ACTUALIZADO("Stock actualizado");

    private final String descripcion;

    TipoMensajeStock(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
