package com.arka.carrito.application.dtos.responses;

import com.arka.carrito.domain.valueobjects.EstadoCarrito;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class CarritoResponseDTO {

    private Long id;
    private Long clienteId;
    private EstadoCarrito estado;
    private List<ItemCarritoResponseDTO> items;
    private BigDecimal total;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    // Constructores
    public CarritoResponseDTO() {}

    public CarritoResponseDTO(Long id, Long clienteId, EstadoCarrito estado, List<ItemCarritoResponseDTO> items, BigDecimal total, LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion) {
        this.id = id;
        this.clienteId = clienteId;
        this.estado = estado;
        this.items = items;
        this.total = total;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public EstadoCarrito getEstado() {
        return estado;
    }

    public void setEstado(EstadoCarrito estado) {
        this.estado = estado;
    }

    public List<ItemCarritoResponseDTO> getItems() {
        return items;
    }

    public void setItems(List<ItemCarritoResponseDTO> items) {
        this.items = items;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}