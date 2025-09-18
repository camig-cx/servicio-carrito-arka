package com.arka.carrito.domain.ports.output;

import com.arka.carrito.domain.entities.Carrito;
import com.arka.carrito.domain.valueobjects.CarritoId;
import com.arka.carrito.domain.valueobjects.ClienteId;
import com.arka.carrito.domain.valueobjects.EstadoCarrito;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CarritoRepository {
    Carrito save(Carrito carrito);
    Optional<Carrito> findById(CarritoId id);
    Optional<Carrito> findByClienteIdAndEstado(ClienteId clienteId, EstadoCarrito estado);
    void deleteById(CarritoId id);
    
    /**
     * Busca carritos en un estado específico que no han sido actualizados después de la fecha límite
     * @param estado Estado del carrito a buscar
     * @param fechaLimite Fecha límite de última actualización
     * @return Lista de carritos inactivos
     */
    List<Carrito> findCarritosInactivosPorTiempo(EstadoCarrito estado, LocalDateTime fechaLimite);
}
