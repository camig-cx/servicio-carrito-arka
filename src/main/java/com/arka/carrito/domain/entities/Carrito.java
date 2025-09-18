package com.arka.carrito.domain.entities;

import com.arka.carrito.domain.valueobjects.CarritoId;
import com.arka.carrito.domain.valueobjects.ClienteId;
import com.arka.carrito.domain.valueobjects.EstadoCarrito;
import com.arka.carrito.domain.valueobjects.CarritoItemId;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Carrito {
    private CarritoId id;
    private ClienteId clienteId;
    private EstadoCarrito estado;
    private List<CarritoItem> items;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    private Carrito(CarritoId id, ClienteId clienteId, EstadoCarrito estado,
                    List<CarritoItem> items, LocalDateTime fechaCreacion,
                    LocalDateTime fechaActualizacion) {
        this.id = id;
        this.clienteId = clienteId;
        this.estado = estado != null ? estado : EstadoCarrito.ABIERTO;
        this.items = items != null ? new ArrayList<>(items) : new ArrayList<>();
        this.fechaCreacion = fechaCreacion != null ? fechaCreacion : LocalDateTime.now();
        this.fechaActualizacion = fechaActualizacion != null ? fechaActualizacion : this.fechaCreacion;
    }

    public static Carrito crear(CarritoId id, ClienteId clienteId) {
        return new Carrito(id, clienteId, EstadoCarrito.ABIERTO, new ArrayList<>(),
                LocalDateTime.now(), LocalDateTime.now());
    }

    public static Carrito recrear(CarritoId id, ClienteId clienteId, EstadoCarrito estado,
                                  List<CarritoItem> items, LocalDateTime fechaCreacion,
                                  LocalDateTime fechaActualizacion) {
        return new Carrito(id, clienteId, estado, items, fechaCreacion, fechaActualizacion);
    }

    public void agregarItem(CarritoItem item) {
        if (this.items == null) {
            this.items = new ArrayList<>();
        }

        Optional<CarritoItem> itemExistente = items.stream()
                .filter(i -> i.getProductoId().equals(item.getProductoId()))
                .findFirst();

        if (itemExistente.isPresent()) {
            CarritoItem itemActual = itemExistente.get();
            itemActual.aumentarCantidad(item.getCantidad());
        } else {
            items.add(item);
        }

        actualizarFecha();
    }

    public void eliminarItem(CarritoItemId itemId) {
        if (items != null) {
            items.removeIf(item -> item.getId().equals(itemId));
            actualizarFecha();
        }
    }

    public void cerrarCarrito() {
        this.estado = EstadoCarrito.CERRADO;
        actualizarFecha();
    }

    public void marcarComoAbandonado() {
        this.estado = EstadoCarrito.ABANDONADO;
        actualizarFecha();
    }

    public void reactivarCarrito() {
        if (this.estado == EstadoCarrito.ABANDONADO) {
            this.estado = EstadoCarrito.ABIERTO;
            actualizarFecha();
        }
    }

    public boolean esAbandonado() {
        return this.estado == EstadoCarrito.ABANDONADO;
    }

    public boolean esAbierto() {
        return this.estado == EstadoCarrito.ABIERTO;
    }

    public boolean esCerrado() {
        return this.estado == EstadoCarrito.CERRADO;
    }

    private void actualizarFecha() {
        this.fechaActualizacion = LocalDateTime.now();
    }

    public CarritoId getId() {
        return id;
    }

    public ClienteId getClienteId() {
        return clienteId;
    }

    public EstadoCarrito getEstado() {
        return estado;
    }

    public List<CarritoItem> getItems() {
        return items != null ? new ArrayList<>(items) : new ArrayList<>();
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setId(CarritoId id) {
        this.id = id;
    }

    public BigDecimal calcularTotal() {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return items.stream()
                .map(item -> item.getPrecioUnitario().multiply(new BigDecimal(item.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Carrito carrito = (Carrito) o;
        return Objects.equals(id, carrito.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Carrito{" +
                "id=" + id +
                ", clienteId=" + clienteId +
                ", estado=" + estado +
                ", items=" + (items != null ? items.size() : 0) + " items" +
                ", fechaCreacion=" + fechaCreacion +
                ", fechaActualizacion=" + fechaActualizacion +
                '}';
    }
}
