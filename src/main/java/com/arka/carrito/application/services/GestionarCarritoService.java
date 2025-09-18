package com.arka.carrito.application.services;

import com.arka.carrito.application.dtos.requests.AgregarItemRequestDTO;
import com.arka.carrito.application.dtos.requests.ActualizarCantidadItemRequestDTO;
import com.arka.carrito.application.dtos.responses.CarritoResponseDTO;
import com.arka.carrito.application.dtos.responses.CarritoResponseConStockDTO;
import com.arka.carrito.application.mappers.CarritoResponseMapper;
import com.arka.carrito.domain.entities.Carrito;
import com.arka.carrito.domain.exceptions.CarritoNoEncontradoException;
import com.arka.carrito.domain.exceptions.ItemNoEncontradoException;
import com.arka.carrito.domain.ports.input.GestionarCarritoInputPort;
import com.arka.carrito.domain.usecases.ActualizarCantidadItemUseCase;
import com.arka.carrito.domain.usecases.AgregarItemAlCarritoUseCase;
import com.arka.carrito.domain.usecases.EliminarCarritoUseCase;
import com.arka.carrito.domain.usecases.EliminarItemDelCarritoUseCase;
import com.arka.carrito.domain.usecases.ObtenerCarritoUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class GestionarCarritoService implements GestionarCarritoInputPort {

    private final AgregarItemAlCarritoUseCase agregarItemAlCarritoUseCase;
    private final ObtenerCarritoUseCase obtenerCarritoUseCase;
    private final EliminarItemDelCarritoUseCase eliminarItemDelCarritoUseCase;
    private final ActualizarCantidadItemUseCase actualizarCantidadItemUseCase;
    private final EliminarCarritoUseCase eliminarCarritoUseCase;
    private final CarritoResponseMapper carritoResponseMapper;

    @Override
    public CarritoResponseConStockDTO agregarItem(AgregarItemRequestDTO request) {
        log.debug("Agregando item al carrito con gestión de stock: {}", request);
        
        // Ejecutar caso de uso con gestión de stock
        AgregarItemAlCarritoUseCase.ResultadoAgregarItem resultado = agregarItemAlCarritoUseCase.ejecutar(
                request.getClienteId(),
                request.getProductoId(),
                request.getCantidad()
        );
        
        // Convertir a DTO de respuesta
        if (resultado.isExitoso()) {
            CarritoResponseDTO carritoDTO = carritoResponseMapper.toCarritoResponseDTO(resultado.getCarrito());
            List<CarritoResponseConStockDTO.MensajeStockDTO> mensajes = new ArrayList<>();
            
            // Agregar mensaje de stock si hay información
            if (resultado.getResultadoStock() != null) {
                mensajes.add(CarritoResponseConStockDTO.MensajeStockDTO.fromResultadoStock(
                    request.getProductoId(), 
                    resultado.getResultadoStock()
                ));
            }
            
            boolean stockCompleto = resultado.getTipo() == AgregarItemAlCarritoUseCase.ResultadoAgregarItem.TipoResultado.EXITOSO;
            return new CarritoResponseConStockDTO(carritoDTO, mensajes, stockCompleto);
            
        } else {
            // Sin stock disponible
            List<CarritoResponseConStockDTO.MensajeStockDTO> mensajes = List.of(
                CarritoResponseConStockDTO.MensajeStockDTO.fromResultadoStock(
                    request.getProductoId(), 
                    resultado.getResultadoStock()
                )
            );
            return new CarritoResponseConStockDTO(null, mensajes, false);
        }
    }

    @Override
    public CarritoResponseDTO obtenerCarritoPorId(Long id) {
        log.debug("Obteniendo carrito por ID: {}", id);
        
        Optional<Carrito> carritoOpt = obtenerCarritoUseCase.ejecutarPorId(id);
        return carritoOpt.map(carritoResponseMapper::toCarritoResponseDTO)
                .orElseThrow(() -> new CarritoNoEncontradoException(id));
    }

    @Override
    public CarritoResponseDTO obtenerCarritoPorClienteId(Long clienteId) {
        log.debug("Obteniendo carrito por cliente ID: {}", clienteId);
        
        Optional<Carrito> carritoOpt = obtenerCarritoUseCase.ejecutarPorClienteId(clienteId);
        return carritoOpt.map(carritoResponseMapper::toCarritoResponseDTO)
                .orElseThrow(() -> new CarritoNoEncontradoException(clienteId, "estado ABIERTO"));
    }

    @Override
    public CarritoResponseConStockDTO actualizarCantidadItem(Long carritoId, ActualizarCantidadItemRequestDTO request) {
        log.debug("Actualizando cantidad de item con gestión de stock: carritoId={}, request={}", carritoId, request);
        
        ActualizarCantidadItemUseCase.ResultadoActualizarCantidad resultado = actualizarCantidadItemUseCase.ejecutar(
                carritoId, 
                request.getItemId(), 
                request.getNuevaCantidad()
        );
        
        if (resultado.isExitoso()) {
            CarritoResponseDTO carritoDTO = carritoResponseMapper.toCarritoResponseDTO(resultado.getCarrito());
            List<CarritoResponseConStockDTO.MensajeStockDTO> mensajes = new ArrayList<>();
            
            // Agregar mensaje de stock si hay información
            if (resultado.getResultadoStock() != null) {
                // Necesitamos obtener el producto ID del item actualizado
                Long productoId = obtenerProductoIdDelItem(resultado.getCarrito(), request.getItemId());
                if (productoId != null) {
                    mensajes.add(CarritoResponseConStockDTO.MensajeStockDTO.fromResultadoStock(
                        productoId, 
                        resultado.getResultadoStock()
                    ));
                }
            }
            
            boolean stockCompleto = resultado.getTipo() == ActualizarCantidadItemUseCase.ResultadoActualizarCantidad.TipoResultado.EXITOSO;
            return new CarritoResponseConStockDTO(carritoDTO, mensajes, stockCompleto);
            
        } else {
            throw new ItemNoEncontradoException(request.getItemId(), carritoId);
        }
    }

    @Override
    public CarritoResponseConStockDTO eliminarItem(Long carritoId, Long itemId) {
        log.debug("Eliminando item con liberación de stock: carritoId={}, itemId={}", carritoId, itemId);
        
        EliminarItemDelCarritoUseCase.ResultadoEliminarItem resultado = eliminarItemDelCarritoUseCase.ejecutar(carritoId, itemId);
        
        if (resultado.isExitoso()) {
            CarritoResponseDTO carritoDTO = carritoResponseMapper.toCarritoResponseDTO(resultado.getCarrito());
            List<CarritoResponseConStockDTO.MensajeStockDTO> mensajes = new ArrayList<>();
            
            // Agregar mensaje de stock liberado si hay información
            if (resultado.getResultadoStock() != null) {
                // Para eliminar item, el producto ID viene implícito en el resultado de stock
                mensajes.add(new CarritoResponseConStockDTO.MensajeStockDTO(
                    null, // No tenemos el producto ID en este punto
                    resultado.getResultadoStock().getMensaje(),
                    resultado.getResultadoStock().getTipo(),
                    resultado.getResultadoStock().getCantidadSolicitada(),
                    resultado.getResultadoStock().getCantidadAsignada()
                ));
            }
            
            return new CarritoResponseConStockDTO(carritoDTO, mensajes, true);
            
        } else {
            throw new CarritoNoEncontradoException(carritoId);
        }
    }

    @Override
    public void eliminarCarrito(Long id) {
        log.debug("Eliminando carrito: id={}", id);
        
        boolean eliminado = eliminarCarritoUseCase.ejecutar(id);
        if (!eliminado) {
            throw new CarritoNoEncontradoException(id);
        }
    }

    /**
     * Método auxiliar para obtener el producto ID de un item específico
     */
    private Long obtenerProductoIdDelItem(Carrito carrito, Long itemId) {
        return carrito.getItems().stream()
                .filter(item -> item.getId() != null && item.getId().value().equals(itemId))
                .map(item -> item.getProductoId().value())
                .findFirst()
                .orElse(null);
    }
}
