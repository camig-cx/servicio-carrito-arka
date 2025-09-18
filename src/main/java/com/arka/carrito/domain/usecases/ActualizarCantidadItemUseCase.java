package com.arka.carrito.domain.usecases;

import com.arka.carrito.domain.entities.Carrito;
import com.arka.carrito.domain.entities.CarritoItem;
import com.arka.carrito.domain.ports.output.CarritoRepository;
import com.arka.carrito.domain.ports.output.StockRepository;
import com.arka.carrito.domain.valueobjects.CarritoId;
import com.arka.carrito.domain.valueobjects.CarritoItemId;
import com.arka.carrito.domain.valueobjects.ProductoId;
import com.arka.carrito.domain.valueobjects.ResultadoStock;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@RequiredArgsConstructor
@Slf4j
public class ActualizarCantidadItemUseCase {
    
    private final CarritoRepository carritoRepository;
    private final StockRepository stockRepository;

    @Transactional
    public ResultadoActualizarCantidad ejecutar(Long carritoId, Long itemId, Integer nuevaCantidad) {
        log.info("Actualizando cantidad con gestión de stock");
        log.info("Carrito: {}, Item: {}, Nueva cantidad: {}", carritoId, itemId, nuevaCantidad);

        CarritoId cId = new CarritoId(carritoId);
        CarritoItemId iId = new CarritoItemId(itemId);

        Optional<Carrito> carritoOpt = carritoRepository.findById(cId);
        if (carritoOpt.isEmpty()) {
            log.warn("Carrito {} no encontrado", carritoId);
            return ResultadoActualizarCantidad.carritoNoEncontrado(carritoId);
        }

        Carrito carrito = carritoOpt.get();

        Optional<CarritoItem> itemOpt = carrito.getItems().stream()
                .filter(item -> item.getId().equals(iId))
                .findFirst();
        
        if (itemOpt.isEmpty()) {
            log.warn("Item {} no encontrado en carrito {}", itemId, carritoId);
            return ResultadoActualizarCantidad.itemNoEncontrado(carritoId, itemId);
        }

        CarritoItem item = itemOpt.get();
        ProductoId productoId = item.getProductoId();
        Integer cantidadActual = item.getCantidad();
        
        log.info("Item encontrado - Producto: {}, Cantidad actual: {}", productoId.value(), cantidadActual);

        Integer diferencia = nuevaCantidad - cantidadActual;
        
        if (diferencia == 0) {
            log.info("Sin cambios en cantidad - retornando carrito actual");
            return ResultadoActualizarCantidad.sinCambios(carrito);
        }

        ResultadoStock resultadoStock;
        
        if (diferencia > 0) {
            log.info("Incrementando cantidad - necesita reservar {} unidades adicionales", diferencia);
            resultadoStock = stockRepository.reservarStock(productoId, diferencia);
            
            if (resultadoStock.esSinStock()) {
                log.warn("No hay stock suficiente para incrementar cantidad");
                return ResultadoActualizarCantidad.stockInsuficiente(carrito, resultadoStock);
            }
            
            Integer nuevaCantidadReal = cantidadActual + resultadoStock.getCantidadAsignada();
            item.setCantidad(nuevaCantidadReal);
            
        } else {
            Integer cantidadALiberar = Math.abs(diferencia);
            log.info("Decrementando cantidad - liberando {} unidades", cantidadALiberar);
            
            resultadoStock = stockRepository.liberarStock(productoId, cantidadALiberar);
            item.setCantidad(nuevaCantidad);
        }

        Carrito carritoActualizado = carritoRepository.save(carrito);
        log.info("Cantidad actualizada exitosamente");

        if (diferencia > 0 && resultadoStock.esStockParcial()) {
            return ResultadoActualizarCantidad.stockParcial(carritoActualizado, resultadoStock);
        } else {
            return ResultadoActualizarCantidad.exitoso(carritoActualizado, resultadoStock);
        }
    }

    /**
     * Resultado de actualizar cantidad de un item
     */
    public static class ResultadoActualizarCantidad {
        private final boolean exitoso;
        private final Carrito carrito;
        private final ResultadoStock resultadoStock;
        private final String mensaje;
        private final TipoResultado tipo;

        private ResultadoActualizarCantidad(boolean exitoso, Carrito carrito, ResultadoStock resultadoStock, 
                                          String mensaje, TipoResultado tipo) {
            this.exitoso = exitoso;
            this.carrito = carrito;
            this.resultadoStock = resultadoStock;
            this.mensaje = mensaje;
            this.tipo = tipo;
        }

        public static ResultadoActualizarCantidad exitoso(Carrito carrito, ResultadoStock resultadoStock) {
            return new ResultadoActualizarCantidad(
                true, carrito, resultadoStock, "Cantidad actualizada exitosamente", TipoResultado.EXITOSO
            );
        }

        public static ResultadoActualizarCantidad stockParcial(Carrito carrito, ResultadoStock resultadoStock) {
            return new ResultadoActualizarCantidad(
                true, carrito, resultadoStock, resultadoStock.getMensaje(), TipoResultado.STOCK_PARCIAL
            );
        }

        public static ResultadoActualizarCantidad stockInsuficiente(Carrito carrito, ResultadoStock resultadoStock) {
            return new ResultadoActualizarCantidad(
                false, carrito, resultadoStock, "Stock insuficiente para la cantidad solicitada", TipoResultado.STOCK_INSUFICIENTE
            );
        }

        public static ResultadoActualizarCantidad carritoNoEncontrado(Long carritoId) {
            return new ResultadoActualizarCantidad(
                false, null, null, "Carrito no encontrado: " + carritoId, TipoResultado.CARRITO_NO_ENCONTRADO
            );
        }

        public static ResultadoActualizarCantidad itemNoEncontrado(Long carritoId, Long itemId) {
            return new ResultadoActualizarCantidad(
                false, null, null, "Item " + itemId + " no encontrado en carrito " + carritoId, TipoResultado.ITEM_NO_ENCONTRADO
            );
        }

        public static ResultadoActualizarCantidad sinCambios(Carrito carrito) {
            return new ResultadoActualizarCantidad(
                true, carrito, null, "Sin cambios en cantidad", TipoResultado.SIN_CAMBIOS
            );
        }

        public boolean isExitoso() { return exitoso; }
        public Carrito getCarrito() { return carrito; }
        public ResultadoStock getResultadoStock() { return resultadoStock; }
        public String getMensaje() { return mensaje; }
        public TipoResultado getTipo() { return tipo; }

        public enum TipoResultado {
            EXITOSO,
            STOCK_PARCIAL,
            STOCK_INSUFICIENTE,
            CARRITO_NO_ENCONTRADO,
            ITEM_NO_ENCONTRADO,
            SIN_CAMBIOS
        }
    }
}
