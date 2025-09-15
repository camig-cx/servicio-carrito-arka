package com.arka.carrito.domain.valueobjects;

import java.util.Objects;

public final class ProductoId {
    private final Long value;

    public ProductoId(Long value) {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("El ID del producto debe ser un valor positivo.");
        }
        this.value = value;
    }

    public Long value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductoId that = (ProductoId) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "ProductoId{" +
                "value=" + value +
                '}';
    }
}