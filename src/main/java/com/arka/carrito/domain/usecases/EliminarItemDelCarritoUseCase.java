package com.arka.carrito.domain.usecases;

import com.arka.carrito.domain.entities.Carrito;
import com.arka.carrito.domain.ports.output.CarritoRepository;
import com.arka.carrito.domain.valueobjects.CarritoId;
import com.arka.carrito.domain.valueobjects.CarritoItemId;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

@RequiredArgsConstructor
public class EliminarItemDelCarritoUseCase {

    private final CarritoRepository carritoRepository;

    public Optional<Carrito> ejecutar(Long carritoId, Long itemId) {
        CarritoId cId = new CarritoId(carritoId);
        CarritoItemId iId = new CarritoItemId(itemId);

        // 1. Buscar el carrito
        Optional<Carrito> carritoOpt = carritoRepository.findById(cId);

        if (carritoOpt.isPresent()) {
            Carrito carrito = carritoOpt.get();
            // 2. Eliminar el item
            carrito.eliminarItem(iId);
            // 3. Guardar el carrito actualizado
            Carrito carritoActualizado = carritoRepository.save(carrito);
            return Optional.of(carritoActualizado);
        }

        return Optional.empty();
    }
}