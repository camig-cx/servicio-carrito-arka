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
public class EliminarItemDelCarritoUseCase {

    private final CarritoRepository carritoRepository;
    private final StockRepository stockRepository;

    @Transactional
    public ResultadoEliminarItem ejecutar(Long carritoId, Long itemId) {
        log.info("Eliminando item con liberación de stock");
        log.info("Carrito: {}, Item: {}", carritoId, itemId);

        CarritoId cId = new CarritoId(carritoId);
        CarritoItemId iId = new CarritoItemId(itemId);

        Optional<Carrito> carritoOpt = carritoRepository.findById(cId);
        if (carritoOpt.isEmpty()) {
            log.warn("Carrito {} no encontrado", carritoId);
            return ResultadoEliminarItem.carritoNoEncontrado(carritoId);
        }

        Carrito carrito = carritoOpt.get();

        Optional<CarritoItem> itemOpt = carrito.getItems().stream()
                .filter(item -> item.getId().equals(iId))
                .findFirst();

        if (itemOpt.isEmpty()) {
            log.warn("Item {} no encontrado en carrito {}", itemId, carritoId);
            return ResultadoEliminarItem.itemNoEncontrado(carritoId, itemId);
        }

        CarritoItem item = itemOpt.get();
        ProductoId productoId = item.getProductoId();
        Integer cantidadALiberar = item.getCantidad();

        log.info("Item encontrado - Producto: {}, Cantidad a liberar: {}", productoId.value(), cantidadALiberar);

        log.info("Liberando stock de {} unidades para producto {}", cantidadALiberar, productoId.value());
        ResultadoStock resultadoStock = stockRepository.liberarStock(productoId, cantidadALiberar);

        if (!resultadoStock.isExitoso()) {
            log.error("Error liberando stock para producto {}", productoId.value());
            return ResultadoEliminarItem.errorLiberandoStock(carrito, resultadoStock);
        }

        carrito.eliminarItem(iId);
        log.info("Item eliminado del carrito");

        Carrito carritoActualizado = carritoRepository.save(carrito);
        log.info("Item eliminado exitosamente y stock liberado");

        return ResultadoEliminarItem.exitoso(carritoActualizado, resultadoStock);
    }

    /**
     * Resultado de eliminar un item del carrito
     */
    public static class ResultadoEliminarItem {
        private final boolean exitoso;
        private final Carrito carrito;
        private final ResultadoStock resultadoStock;
        private final String mensaje;
        private final TipoResultado tipo;

        private ResultadoEliminarItem(boolean exitoso, Carrito carrito, ResultadoStock resultadoStock, 
                                    String mensaje, TipoResultado tipo) {
            this.exitoso = exitoso;
            this.carrito = carrito;
            this.resultadoStock = resultadoStock;
            this.mensaje = mensaje;
            this.tipo = tipo;
        }

        public static ResultadoEliminarItem exitoso(Carrito carrito, ResultadoStock resultadoStock) {
            return new ResultadoEliminarItem(
                true, carrito, resultadoStock, "Item eliminado exitosamente y stock liberado", TipoResultado.EXITOSO
            );
        }

        public static ResultadoEliminarItem carritoNoEncontrado(Long carritoId) {
            return new ResultadoEliminarItem(
                false, null, null, "Carrito no encontrado: " + carritoId, TipoResultado.CARRITO_NO_ENCONTRADO
            );
        }

        public static ResultadoEliminarItem itemNoEncontrado(Long carritoId, Long itemId) {
            return new ResultadoEliminarItem(
                false, null, null, "Item " + itemId + " no encontrado en carrito " + carritoId, TipoResultado.ITEM_NO_ENCONTRADO
            );
        }

        public static ResultadoEliminarItem errorLiberandoStock(Carrito carrito, ResultadoStock resultadoStock) {
            return new ResultadoEliminarItem(
                false, carrito, resultadoStock, "Error liberando stock: " + resultadoStock.getMensaje(), TipoResultado.ERROR_STOCK
            );
        }

        public boolean isExitoso() { return exitoso; }
        public Carrito getCarrito() { return carrito; }
        public ResultadoStock getResultadoStock() { return resultadoStock; }
        public String getMensaje() { return mensaje; }
        public TipoResultado getTipo() { return tipo; }

        public enum TipoResultado {
            EXITOSO,
            CARRITO_NO_ENCONTRADO,
            ITEM_NO_ENCONTRADO,
            ERROR_STOCK
        }
    }
}
