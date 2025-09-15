package com.arka.carrito.infrastructure.adapters.output.persistence.repositories;

import com.arka.carrito.domain.valueobjects.EstadoCarrito;
import com.arka.carrito.infrastructure.adapters.output.persistence.entities.CarritoData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CarritoJpaRepository extends JpaRepository<CarritoData, Long> {

    Optional<CarritoData> findByClienteIdAndEstado(Long clienteId, EstadoCarrito estado);

    @Query("SELECT c FROM CarritoData c LEFT JOIN FETCH c.items WHERE c.clienteId = :clienteId AND c.estado = :estado")
    Optional<CarritoData> findByClienteIdAndEstadoWithItems(@Param("clienteId") Long clienteId, @Param("estado") EstadoCarrito estado);

    @Query("SELECT c FROM CarritoData c LEFT JOIN FETCH c.items WHERE c.id = :id")
    Optional<CarritoData> findByIdWithItems(@Param("id") Long id);

    List<CarritoData> findByEstadoAndFechaActualizacionBefore(EstadoCarrito estado, LocalDateTime fechaLimite);
}