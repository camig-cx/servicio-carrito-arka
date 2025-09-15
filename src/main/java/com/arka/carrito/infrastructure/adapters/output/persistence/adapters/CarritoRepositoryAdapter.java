package com.arka.carrito.infrastructure.adapters.output.persistence.adapters;

import com.arka.carrito.domain.entities.Carrito;
import com.arka.carrito.domain.ports.output.CarritoRepository;
import com.arka.carrito.domain.valueobjects.CarritoId;
import com.arka.carrito.domain.valueobjects.ClienteId;
import com.arka.carrito.domain.valueobjects.EstadoCarrito;
import com.arka.carrito.infrastructure.adapters.output.persistence.entities.CarritoData;
import com.arka.carrito.infrastructure.adapters.output.persistence.entities.CarritoItemData;
import com.arka.carrito.infrastructure.adapters.output.persistence.mappers.CarritoMapper;
import com.arka.carrito.infrastructure.adapters.output.persistence.repositories.CarritoJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@Slf4j
@RequiredArgsConstructor
public class CarritoRepositoryAdapter implements CarritoRepository {

    private final CarritoJpaRepository jpaRepository;
    private final CarritoMapper carritoMapper;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<Carrito> findByClienteIdAndEstado(ClienteId clienteId, EstadoCarrito estado) {
        return jpaRepository.findByClienteIdAndEstadoWithItems(clienteId.value(), estado)
                .map(carritoMapper::toDomain);
    }

    @Override
    public Optional<Carrito> findById(CarritoId id) {
        return jpaRepository.findByIdWithItems(id.value())
                .map(carritoMapper::toDomain);
    }

    @Override
    @Transactional
    public Carrito save(Carrito carrito) {
        log.debug("Guardando carrito: {}", carrito);

        // Convertir dominio a data
        CarritoData carritoData = carritoMapper.toData(carrito);

        log.debug("CarritoData mapeado: id={}, items={}",
                carritoData.getId(),
                carritoData.getItems() != null ? carritoData.getItems().size() : 0);

        // ⭐ CRÍTICO: Manejo específico para entidades detached
        CarritoData managedCarritoData;

        if (carritoData.getId() != null) {
            // Carrito existente - usar merge para manejar entidades detached
            log.debug("Carrito existente - usando merge para manejar detached entities");

            // ⭐ CRÍTICO: Limpiar items existentes para evitar conflictos
            Optional<CarritoData> existingCarrito = jpaRepository.findById(carritoData.getId());
            if (existingCarrito.isPresent()) {
                CarritoData existing = existingCarrito.get();
                existing.getItems().clear();
                entityManager.flush(); // Forzar eliminación de items antiguos

                // Agregar items nuevos/actualizados
                if (carritoData.getItems() != null) {
                    for (CarritoItemData item : carritoData.getItems()) {
                        item.setCarrito(existing); // ⭐ ESTABLECER RELACIÓN
                        existing.getItems().add(item);
                    }
                }

                // Actualizar campos del carrito
                existing.setEstado(carritoData.getEstado());
                existing.setFechaActualizacion(carritoData.getFechaActualizacion());

                managedCarritoData = entityManager.merge(existing);
            } else {
                managedCarritoData = entityManager.merge(carritoData);
            }
        } else {
            // Carrito nuevo - usar persist
            log.debug("Carrito nuevo - usando persist");

            // Asegurar relaciones bidireccionales
            if (carritoData.getItems() != null) {
                for (CarritoItemData item : carritoData.getItems()) {
                    item.setCarrito(carritoData);
                }
            }

            entityManager.persist(carritoData);
            managedCarritoData = carritoData;
        }

        // ⭐ CRÍTICO: Forzar flush para asegurar persistencia inmediata
        entityManager.flush();

        log.debug("CarritoData guardado: id={}, items_count={}",
                managedCarritoData.getId(),
                managedCarritoData.getItems() != null ? managedCarritoData.getItems().size() : 0);

        // Convertir de vuelta a dominio
        Carrito savedCarrito = carritoMapper.toDomain(managedCarritoData);

        log.debug("Carrito convertido a dominio: id={}, items_count={}",
                savedCarrito.getId(),
                savedCarrito.getItems() != null ? savedCarrito.getItems().size() : 0);

        return savedCarrito;
    }

    @Override
    public void deleteById(CarritoId id) {
        jpaRepository.deleteById(id.value());
    }

    @Override
    public List<Carrito> findByEstadoAndFechaActualizacionBefore(EstadoCarrito estado, LocalDateTime fechaLimite) {
        return jpaRepository.findByEstadoAndFechaActualizacionBefore(estado, fechaLimite).stream()
                .map(carritoMapper::toDomain)
                .collect(Collectors.toList());
    }
}
