package com.arka.carrito.domain.ports.input;

import com.arka.carrito.application.dtos.requests.AgregarItemRequestDTO;
import com.arka.carrito.application.dtos.requests.ActualizarCantidadItemRequestDTO;
import com.arka.carrito.application.dtos.responses.CarritoResponseDTO;
import com.arka.carrito.application.dtos.responses.CarritoResponseConStockDTO;

public interface GestionarCarritoInputPort {
    CarritoResponseConStockDTO agregarItem(AgregarItemRequestDTO request);
    CarritoResponseDTO obtenerCarritoPorId(Long id);
    CarritoResponseDTO obtenerCarritoPorClienteId(Long clienteId);
    CarritoResponseConStockDTO actualizarCantidadItem(Long carritoId, ActualizarCantidadItemRequestDTO request);
    CarritoResponseConStockDTO eliminarItem(Long carritoId, Long itemId);
    void eliminarCarrito(Long id);
}
