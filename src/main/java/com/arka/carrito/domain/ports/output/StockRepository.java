package com.arka.carrito.domain.ports.output;

import com.arka.carrito.domain.valueobjects.ProductoId;
import com.arka.carrito.domain.valueobjects.ResultadoStock;
import com.arka.carrito.domain.valueobjects.Stock;

import java.util.Optional;

/**
 * Puerto de salida para gestión de stock de productos
 */
public interface StockRepository {

    /**
     * Obtiene el stock actual de un producto
     * 
     * @param productoId ID del producto
     * @return Stock actual si el producto existe
     */
    Optional<Stock> obtenerStock(ProductoId productoId);

    /**
     * Reserva stock para un producto (decrementa)
     * 
     * @param productoId ID del producto
     * @param cantidad Cantidad a reservar
     * @return Resultado de la operación con información del stock
     */
    ResultadoStock reservarStock(ProductoId productoId, Integer cantidad);

    /**
     * Libera stock de un producto (incrementa)
     * 
     * @param productoId ID del producto
     * @param cantidad Cantidad a liberar
     * @return Resultado de la operación
     */
    ResultadoStock liberarStock(ProductoId productoId, Integer cantidad);

    /**
     * Actualiza el stock directamente a un valor específico
     * 
     * @param productoId ID del producto
     * @param nuevoStock Nuevo valor de stock
     * @return true si la actualización fue exitosa
     */
    boolean actualizarStock(ProductoId productoId, Integer nuevoStock);

    /**
     * Verifica si hay suficiente stock sin modificarlo
     * 
     * @param productoId ID del producto
     * @param cantidadRequerida Cantidad requerida
     * @return true si hay suficiente stock
     */
    boolean verificarDisponibilidad(ProductoId productoId, Integer cantidadRequerida);

    /**
     * Obtiene información completa de stock y producto
     * 
     * @param productoId ID del producto
     * @return Información de stock y producto si existe
     */
    Optional<ProductoConStock> obtenerProductoConStock(ProductoId productoId);

    /**
     * Clase interna para información de producto con stock
     */
    class ProductoConStock {
        private final ProductoId productoId;
        private final String nombre;
        private final Stock stock;
        private final boolean activo;

        public ProductoConStock(ProductoId productoId, String nombre, Stock stock, boolean activo) {
            this.productoId = productoId;
            this.nombre = nombre;
            this.stock = stock;
            this.activo = activo;
        }

        // Getters
        public ProductoId getProductoId() { return productoId; }
        public String getNombre() { return nombre; }
        public Stock getStock() { return stock; }
        public boolean isActivo() { return activo; }

        @Override
        public String toString() {
            return String.format("ProductoConStock{id=%s, nombre='%s', stock=%s, activo=%s}", 
                               productoId.value(), nombre, stock, activo);
        }
    }
}
