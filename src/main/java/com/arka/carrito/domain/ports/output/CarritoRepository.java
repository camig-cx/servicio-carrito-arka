package com.arka.carrito.domain.ports.output;

import com.arka.carrito.domain.entities.Carrito;
import com.arka.carrito.domain.valueobjects.CarritoId;
import com.arka.carrito.domain.valueobjects.ClienteId;
import com.arka.carrito.domain.valueobjects.EstadoCarrito;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CarritoRepository {
    Optional<Carrito> findByClienteIdAndEstado(ClienteId clienteId, EstadoCarrito estado);
    Optional<Carrito> findById(CarritoId id);
    Carrito save(Carrito carrito);
    void deleteById(CarritoId id);
    List<Carrito> findByEstadoAndFechaActualizacionBefore(EstadoCarrito estado, LocalDateTime fechaLimite);
}