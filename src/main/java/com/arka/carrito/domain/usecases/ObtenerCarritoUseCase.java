package com.arka.carrito.domain.usecases;

import com.arka.carrito.domain.entities.Carrito;
import com.arka.carrito.domain.ports.output.CarritoRepository;
import com.arka.carrito.domain.valueobjects.CarritoId;
import com.arka.carrito.domain.valueobjects.ClienteId;
import com.arka.carrito.domain.valueobjects.EstadoCarrito;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

@RequiredArgsConstructor
public class ObtenerCarritoUseCase {

    private final CarritoRepository carritoRepository;

    public Optional<Carrito> ejecutarPorId(Long id) {
        CarritoId cId = new CarritoId(id);
        return carritoRepository.findById(cId);
    }

    public Optional<Carrito> ejecutarPorClienteId(Long clienteId) {
        ClienteId cId = new ClienteId(clienteId);
        return carritoRepository.findByClienteIdAndEstado(cId, EstadoCarrito.ABIERTO);
    }
}