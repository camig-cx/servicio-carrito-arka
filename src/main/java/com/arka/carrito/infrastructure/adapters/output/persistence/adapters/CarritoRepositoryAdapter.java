package com.arka.carrito.infrastructure.adapters.output.persistence.adapters;

import com.arka.carrito.domain.entities.Carrito;
import com.arka.carrito.domain.ports.output.CarritoRepository;
import com.arka.carrito.domain.valueobjects.CarritoId;
import com.arka.carrito.domain.valueobjects.ClienteId;
import com.arka.carrito.domain.valueobjects.EstadoCarrito;
import com.arka.carrito.infrastructure.adapters.output.persistence.entities.CarritoData;
import com.arka.carrito.infrastructure.adapters.output.persistence.mappers.CarritoMapper;
import com.arka.carrito.infrastructure.adapters.output.persistence.repositories.CarritoJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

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

        CarritoData carritoData = carritoMapper.toData(carrito);
        log.debug("CarritoData mapeado: id={}, items={}",
                carritoData.getId(),
                carritoData.getItems() != null ? carritoData.getItems().size() : 0);

        CarritoData savedCarritoData = jpaRepository.save(carritoData);
        log.debug("CarritoData guardado: id={}, items_count={}",
                savedCarritoData.getId(),
                savedCarritoData.getItems() != null ? savedCarritoData.getItems().size() : 0);

        Carrito savedCarrito = carritoMapper.toDomain(savedCarritoData);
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
    public List<Carrito> findCarritosInactivosPorTiempo(EstadoCarrito estado, LocalDateTime fechaLimite) {
        log.debug("Buscando carritos {} inactivos desde antes de: {}", estado, fechaLimite);
        
        List<CarritoData> carritosData = jpaRepository.findByEstadoAndFechaActualizacionBefore(estado, fechaLimite);
        log.debug("Encontrados {} carritos inactivos en BD", carritosData.size());
        
        return carritosData.stream()
                .map(carritoMapper::toDomain)
                .collect(Collectors.toList());
    }
}
