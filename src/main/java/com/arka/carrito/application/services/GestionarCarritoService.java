package com.arka.carrito.application.services;

import com.arka.carrito.application.dtos.requests.AgregarItemRequestDTO;
import com.arka.carrito.application.dtos.requests.ActualizarCantidadItemRequestDTO;
import com.arka.carrito.application.dtos.responses.CarritoResponseDTO;
import com.arka.carrito.application.mappers.CarritoResponseMapper;
import com.arka.carrito.domain.entities.Carrito;
import com.arka.carrito.domain.ports.input.GestionarCarritoInputPort;
import com.arka.carrito.domain.usecases.AgregarItemAlCarritoUseCase;
import com.arka.carrito.domain.usecases.EliminarItemDelCarritoUseCase;
import com.arka.carrito.domain.usecases.ObtenerCarritoUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GestionarCarritoService implements GestionarCarritoInputPort {

    private final AgregarItemAlCarritoUseCase agregarItemAlCarritoUseCase;
    private final ObtenerCarritoUseCase obtenerCarritoUseCase;
    private final EliminarItemDelCarritoUseCase eliminarItemDelCarritoUseCase;
    private final CarritoResponseMapper carritoResponseMapper;

    @Override
    public CarritoResponseDTO agregarItem(AgregarItemRequestDTO request) {
        // TODO: En una implementación real, deberíamos obtener el precio unitario del producto
        // desde un servicio externo (por ejemplo, el servicio de productos).
        // Por ahora, usamos un valor fijo o lo obtenemos del request si se incluye.
        // Asumiremos que el precio unitario viene en el request o se obtiene de otro lugar.
        // Para este ejemplo, asumiremos un precio fijo de 100.00.
        BigDecimal precioUnitario = BigDecimal.valueOf(100.00); // Valor de ejemplo

        Carrito carrito = agregarItemAlCarritoUseCase.ejecutar(
                request.getClienteId(),
                request.getProductoId(),
                request.getCantidad(),
                precioUnitario
        );
        return carritoResponseMapper.toCarritoResponseDTO(carrito);
    }

    @Override
    public CarritoResponseDTO obtenerCarritoPorId(Long id) {
        Optional<Carrito> carritoOpt = obtenerCarritoUseCase.ejecutarPorId(id);
        return carritoOpt.map(carritoResponseMapper::toCarritoResponseDTO)
                .orElseThrow(() -> new RuntimeException("Carrito no encontrado con ID: " + id));
    }

    @Override
    public CarritoResponseDTO obtenerCarritoPorClienteId(Long clienteId) {
        Optional<Carrito> carritoOpt = obtenerCarritoUseCase.ejecutarPorClienteId(clienteId);
        return carritoOpt.map(carritoResponseMapper::toCarritoResponseDTO)
                .orElseThrow(() -> new RuntimeException("Carrito no encontrado para el cliente ID: " + clienteId));
    }

    @Override
    public CarritoResponseDTO actualizarCantidadItem(Long carritoId, ActualizarCantidadItemRequestDTO request) {
        // TODO: Implementar la lógica para actualizar la cantidad de un item.
        // Esto requerirá un nuevo caso de uso.
        // Por ahora, lanzamos una excepción indicando que no está implementado.
        throw new UnsupportedOperationException("Método no implementado aún.");
    }

    @Override
    public CarritoResponseDTO eliminarItem(Long carritoId, Long itemId) {
        Optional<Carrito> carritoOpt = eliminarItemDelCarritoUseCase.ejecutar(carritoId, itemId);
        return carritoOpt.map(carritoResponseMapper::toCarritoResponseDTO)
                .orElseThrow(() -> new RuntimeException("Carrito no encontrado con ID: " + carritoId));
    }

    @Override
    public void eliminarCarrito(Long id) {
        // TODO: Implementar la lógica para eliminar completamente un carrito.
        // Esto requerirá un nuevo caso de uso o modificar el repositorio.
        // Por ahora, lanzamos una excepción indicando que no está implementado.
        throw new UnsupportedOperationException("Método no implementado aún.");
    }
}