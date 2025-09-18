package com.arka.carrito.domain.usecases;

import com.arka.carrito.domain.entities.Carrito;
import com.arka.carrito.domain.ports.output.CarritoRepository;
import com.arka.carrito.domain.valueobjects.CarritoId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@RequiredArgsConstructor
@Slf4j
public class EliminarCarritoUseCase {
    
    private final CarritoRepository carritoRepository;

    @Transactional
    public boolean ejecutar(Long carritoId) {
        log.debug("Eliminando carrito: carritoId={}", carritoId);

        CarritoId cId = new CarritoId(carritoId);

        // 1. Verificar que el carrito existe
        Optional<Carrito> carritoOpt = carritoRepository.findById(cId);
        
        if (carritoOpt.isPresent()) {
            // 2. Eliminar el carrito (cascade eliminará los items)
            carritoRepository.deleteById(cId);
            log.debug("Carrito eliminado exitosamente: carritoId={}", carritoId);
            return true;
        } else {
            log.warn("Carrito no encontrado para eliminar: carritoId={}", carritoId);
            return false;
        }
    }
}
