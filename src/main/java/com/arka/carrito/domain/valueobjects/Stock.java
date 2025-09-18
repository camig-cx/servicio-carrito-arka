package com.arka.carrito.domain.valueobjects;

import java.util.Objects;

/**
 * Value Object para representar el stock de un producto
 */
public final class Stock {
    private final Integer cantidad;

    public Stock(Integer cantidad) {
        if (cantidad == null || cantidad < 0) {
            throw new IllegalArgumentException("El stock no puede ser nulo o negativo");
        }
        this.cantidad = cantidad;
    }

    public Integer value() {
        return cantidad;
    }

    public boolean esDisponible() {
        return cantidad > 0;
    }

    public boolean esSuficiente(Integer cantidadRequerida) {
        return cantidad >= cantidadRequerida;
    }

    public Stock decrementar(Integer cantidadADecrementar) {
        if (cantidadADecrementar < 0) {
            throw new IllegalArgumentException("No se puede decrementar una cantidad negativa");
        }
        int nuevoStock = cantidad - cantidadADecrementar;
        if (nuevoStock < 0) {
            throw new IllegalArgumentException("No hay suficiente stock disponible");
        }
        return new Stock(nuevoStock);
    }

    public Stock incrementar(Integer cantidadAIncrementar) {
        if (cantidadAIncrementar < 0) {
            throw new IllegalArgumentException("No se puede incrementar una cantidad negativa");
        }
        return new Stock(cantidad + cantidadAIncrementar);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Stock stock = (Stock) o;
        return Objects.equals(cantidad, stock.cantidad);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cantidad);
    }

    @Override
    public String toString() {
        return "Stock{cantidad=" + cantidad + '}';
    }
}
