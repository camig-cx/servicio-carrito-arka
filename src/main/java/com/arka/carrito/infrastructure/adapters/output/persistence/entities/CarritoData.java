package com.arka.carrito.infrastructure.adapters.output.persistence.entities;

import com.arka.carrito.domain.valueobjects.EstadoCarrito;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "carritos")
public class CarritoData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "carrito_id")
    private Long id;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoCarrito estado;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    // ⭐ CRÍTICO: Configuración exacta para CASCADE
    @OneToMany(
            mappedBy = "carrito",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE},
            fetch = FetchType.LAZY,
            orphanRemoval = true
    )
    private List<CarritoItemData> items = new ArrayList<>();

    // Constructores
    public CarritoData() {}

    public CarritoData(Long id, Long clienteId, EstadoCarrito estado, LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion) {
        this.id = id;
        this.clienteId = clienteId;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
        this.items = new ArrayList<>();
    }

    // ⭐ CRÍTICO: Método que GARANTIZA relación bidireccional
    public void addItem(CarritoItemData item) {
        if (this.items == null) {
            this.items = new ArrayList<>();
        }

        // Remover si ya existe (evita duplicados)
        this.items.removeIf(existingItem ->
                existingItem.getProductoId() != null &&
                        existingItem.getProductoId().equals(item.getProductoId())
        );

        // Agregar el nuevo item
        this.items.add(item);

        // ⭐ ESTABLECER RELACIÓN BIDIRECCIONAL
        item.setCarrito(this);
    }

    public void removeItem(CarritoItemData item) {
        if (this.items != null) {
            this.items.remove(item);
            item.setCarrito(null);
        }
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

    public List<CarritoItemData> getItems() {
        return items;
    }

    public void setItems(List<CarritoItemData> items) {
        this.items = items != null ? items : new ArrayList<>();
    }
}
