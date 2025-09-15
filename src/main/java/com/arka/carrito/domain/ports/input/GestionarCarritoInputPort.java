package com.arka.carrito.domain.ports.input;

import com.arka.carrito.application.dtos.requests.AgregarItemRequestDTO;
import com.arka.carrito.application.dtos.requests.ActualizarCantidadItemRequestDTO;
import com.arka.carrito.application.dtos.responses.CarritoResponseDTO;

public interface GestionarCarritoInputPort {
    CarritoResponseDTO agregarItem(AgregarItemRequestDTO request);
    CarritoResponseDTO obtenerCarritoPorId(Long id);
    CarritoResponseDTO obtenerCarritoPorClienteId(Long clienteId);
    CarritoResponseDTO actualizarCantidadItem(Long carritoId, ActualizarCantidadItemRequestDTO request);
    CarritoResponseDTO eliminarItem(Long carritoId, Long itemId);
    void eliminarCarrito(Long id);
}