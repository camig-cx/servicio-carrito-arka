package com.arka.carrito.domain.usecases;

import com.arka.carrito.domain.entities.Carrito;
import com.arka.carrito.domain.entities.CarritoItem;
import com.arka.carrito.domain.ports.output.CarritoRepository;
import com.arka.carrito.domain.valueobjects.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@RequiredArgsConstructor
@Slf4j
public class AgregarItemAlCarritoUseCase {
    private final CarritoRepository carritoRepository;

    @Transactional  // ⭐ CRÍTICO: Garantizar transacción
    public Carrito ejecutar(Long clienteId, Long productoId, Integer cantidad, BigDecimal precioUnitario) {
        log.debug("Ejecutando caso de uso: clienteId={}, productoId={}, cantidad={}", clienteId, productoId, cantidad);

        ClienteId cId = new ClienteId(clienteId);
        ProductoId pId = new ProductoId(productoId);

        // 1. Buscar carrito existente
        Carrito carrito = carritoRepository.findByClienteIdAndEstado(cId, EstadoCarrito.ABIERTO)
                .orElseGet(() -> {
                    log.debug("Creando nuevo carrito para cliente: {}", clienteId);
                    return Carrito.crear(null, cId);
                });

        log.debug("Carrito obtenido: id={}, items_actuales={}",
                carrito.getId(),
                carrito.getItems() != null ? carrito.getItems().size() : 0);

        // 2. Crear nuevo item
        CarritoItem item = CarritoItem.crear(null, pId, cantidad, precioUnitario);
        log.debug("Item creado: producto_id={}, cantidad={}", productoId, cantidad);

        // 3. Agregar item al carrito
        carrito.agregarItem(item);
        log.debug("Item agregado al carrito. Total items: {}", carrito.getItems().size());

        // 4. Guardar carrito
        Carrito carritoGuardado = carritoRepository.save(carrito);
        log.debug("Carrito guardado: id={}, items_finales={}",
                carritoGuardado.getId(),
                carritoGuardado.getItems() != null ? carritoGuardado.getItems().size() : 0);

        return carritoGuardado;
    }
}
