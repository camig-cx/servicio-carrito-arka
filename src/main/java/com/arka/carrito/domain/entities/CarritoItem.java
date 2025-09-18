package com.arka.carrito.domain.entities;

import com.arka.carrito.domain.valueobjects.CarritoItemId;
import com.arka.carrito.domain.valueobjects.ProductoId;
import java.math.BigDecimal;
import java.util.Objects;

public class CarritoItem {
    private CarritoItemId id;
    private ProductoId productoId;
    private Integer cantidad;
    private BigDecimal precioUnitario;

    // Constructor privado para forzar el uso del Factory Method
    private CarritoItem(CarritoItemId id, ProductoId productoId, Integer cantidad, BigDecimal precioUnitario) {
        this.id = id;
        setProductoIdInternal(productoId);
        setCantidad(cantidad);
        setPrecioUnitarioInternal(precioUnitario);
    }

    // Factory Method para crear un nuevo item - ACEPTA ID NULO
    public static CarritoItem crear(CarritoItemId id, ProductoId productoId, Integer cantidad, BigDecimal precioUnitario) {
        return new CarritoItem(id, productoId, cantidad, precioUnitario);
    }

    // Métodos de dominio
    public void aumentarCantidad(Integer cantidadAdicional) {
        setCantidad(this.cantidad + cantidadAdicional);
    }

    public void disminuirCantidad(Integer cantidadADisminuir) {
        setCantidad(this.cantidad - cantidadADisminuir);
    }

    public BigDecimal calcularSubtotal() {
        return precioUnitario.multiply(new BigDecimal(cantidad));
    }

    // Getters
    public CarritoItemId getId() {
        return id;
    }

    public ProductoId getProductoId() {
        return productoId;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    // Setter para ID (necesario para el mapper después del save)
    public void setId(CarritoItemId id) {
        this.id = id;
    }

    // Setter público para cantidad (necesario para gestión de stock)
    public void setCantidad(Integer cantidad) {
        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser un valor positivo.");
        }
        this.cantidad = cantidad;
    }

    // Setters privados con validaciones
    private void setProductoIdInternal(ProductoId productoId) {
        if (productoId == null) {
            throw new IllegalArgumentException("El ID del producto no puede ser nulo.");
        }
        this.productoId = productoId;
    }

    private void setPrecioUnitarioInternal(BigDecimal precioUnitario) {
        if (precioUnitario == null || precioUnitario.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser un valor positivo.");
        }
        this.precioUnitario = precioUnitario;
    }

    // Métodos Object
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CarritoItem that = (CarritoItem) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "CarritoItem{" +
                "id=" + id +
                ", productoId=" + productoId +
                ", cantidad=" + cantidad +
                ", precioUnitario=" + precioUnitario +
                '}';
    }
}
