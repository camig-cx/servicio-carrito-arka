package com.arka.carrito.domain.valueobjects;

import java.util.Objects;

public final class CarritoId {
    private final Long value;

    public CarritoId(Long value) {
        // Permitimos null para entidades nuevas que serán persistidas
        if (value != null && value <= 0) {
            throw new IllegalArgumentException("El ID del carrito debe ser un valor positivo.");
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
        CarritoId carritoId = (CarritoId) o;
        return Objects.equals(value, carritoId.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "CarritoId{" +
                "value=" + value +
                '}';
    }
}