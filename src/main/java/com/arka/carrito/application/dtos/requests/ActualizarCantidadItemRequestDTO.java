package com.arka.carrito.application.dtos.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class ActualizarCantidadItemRequestDTO {

    @NotNull(message = "El ID del item no puede ser nulo.")
    private Long itemId;

    @NotNull(message = "La nueva cantidad no puede ser nula.")
    @Positive(message = "La nueva cantidad debe ser un número positivo.")
    private Integer nuevaCantidad;

    // Constructores
    public ActualizarCantidadItemRequestDTO() {}

    public ActualizarCantidadItemRequestDTO(Long itemId, Integer nuevaCantidad) {
        this.itemId = itemId;
        this.nuevaCantidad = nuevaCantidad;
    }

    // Getters y Setters
    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public Integer getNuevaCantidad() {
        return nuevaCantidad;
    }

    public void setNuevaCantidad(Integer nuevaCantidad) {
        this.nuevaCantidad = nuevaCantidad;
    }
}