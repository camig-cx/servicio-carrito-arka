package com.arka.carrito.domain.valueobjects;

import java.util.Objects;

public final class CarritoItemId {
    private final Long value;

    public CarritoItemId(Long value) {
        // Permitimos null para entidades nuevas que serán persistidas
        if (value != null && value <= 0) {
            throw new IllegalArgumentException("El ID del item del carrito debe ser un valor positivo.");
        }
        this.value = value;
    }

    public Long value() {
        return value;
    }

    public boolean isNew() {
        return value == null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CarritoItemId that = (CarritoItemId) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "CarritoItemId{" +
                "value=" + value +
                '}';
    }
}