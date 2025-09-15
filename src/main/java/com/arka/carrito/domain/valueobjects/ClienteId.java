package com.arka.carrito.domain.valueobjects;

import java.util.Objects;

public final class ClienteId {
    private final Long value;

    public ClienteId(Long value) {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("El ID del cliente debe ser un valor positivo.");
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
        ClienteId clienteId = (ClienteId) o;
        return Objects.equals(value, clienteId.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "ClienteId{" +
                "value=" + value +
                '}';
    }
}