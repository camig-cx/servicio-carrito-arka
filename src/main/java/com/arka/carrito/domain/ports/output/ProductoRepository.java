package com.arka.carrito.domain.ports.output;

import com.arka.carrito.domain.valueobjects.ProductoId;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Puerto de salida para obtener información de productos
 * desde servicios externos o base de datos.
 */
public interface ProductoRepository {
    
    /**
     * Obtiene el precio actual de un producto por su ID.
     * 
     * @param productoId ID del producto
     * @return Precio del producto si existe
     */
    Optional<BigDecimal> obtenerPrecioProducto(ProductoId productoId);
    
    /**
     * Verifica si un producto existe.
     * 
     * @param productoId ID del producto
     * @return true si el producto existe, false en caso contrario
     */
    boolean existeProducto(ProductoId productoId);
    
    /**
     * Obtiene información básica del producto.
     * 
     * @param productoId ID del producto
     * @return Información del producto si existe
     */
    Optional<ProductoInfo> obtenerProducto(ProductoId productoId);
    
    /**
     * Clase interna para información básica del producto
     */
    class ProductoInfo {
        private final ProductoId id;
        private final String nombre;
        private final BigDecimal precio;
        private final boolean activo;
        
        public ProductoInfo(ProductoId id, String nombre, BigDecimal precio, boolean activo) {
            this.id = id;
            this.nombre = nombre;
            this.precio = precio;
            this.activo = activo;
        }
        
        public ProductoId getId() { return id; }
        public String getNombre() { return nombre; }
        public BigDecimal getPrecio() { return precio; }
        public boolean isActivo() { return activo; }
    }
}
