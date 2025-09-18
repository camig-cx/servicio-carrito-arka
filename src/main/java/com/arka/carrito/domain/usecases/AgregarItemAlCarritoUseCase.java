package com.arka.carrito.domain.usecases;

import com.arka.carrito.domain.entities.Carrito;
import com.arka.carrito.domain.entities.CarritoItem;
import com.arka.carrito.domain.exceptions.ProductoNoDisponibleException;
import com.arka.carrito.domain.ports.output.CarritoRepository;
import com.arka.carrito.domain.ports.output.ProductoRepository;
import com.arka.carrito.domain.ports.output.StockRepository;
import com.arka.carrito.domain.valueobjects.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Slf4j
public class AgregarItemAlCarritoUseCase {
    private final CarritoRepository carritoRepository;
    private final ProductoRepository productoRepository;
    private final StockRepository stockRepository;

    @Transactional
    public ResultadoAgregarItem ejecutar(Long clienteId, Long productoId, Integer cantidad) {
        log.info("Iniciando agregar item con gestión de stock");
        log.info("Cliente ID: {}, Producto ID: {}, Cantidad solicitada: {}", clienteId, productoId, cantidad);

        ClienteId cId = new ClienteId(clienteId);
        ProductoId pId = new ProductoId(productoId);

        log.info("Validando producto...");
        ProductoRepository.ProductoInfo producto = productoRepository.obtenerProducto(pId)
                .orElseThrow(() -> new ProductoNoDisponibleException(productoId, "Producto no encontrado"));
        
        if (!producto.isActivo()) {
            throw new ProductoNoDisponibleException(productoId, "Producto inactivo");
        }

        log.info("Producto validado: {} - ${}", producto.getNombre(), producto.getPrecio());

        log.info("Verificando y reservando stock...");
        ResultadoStock resultadoStock = stockRepository.reservarStock(pId, cantidad);
        log.info("Resultado de stock: {}", resultadoStock);

        if (resultadoStock.esSinStock()) {
            log.warn("Sin stock disponible para producto {}", productoId);
            return ResultadoAgregarItem.sinStock(clienteId, productoId, cantidad, resultadoStock.getMensaje());
        }

        log.info("Obteniendo carrito...");
        Carrito carrito = carritoRepository.findByClienteIdAndEstado(cId, EstadoCarrito.ABIERTO)
                .orElseGet(() -> {
                    log.info("Creando nuevo carrito para cliente: {}", clienteId);
                    return Carrito.crear(null, cId);
                });

        log.info("Creando item con cantidad asignada: {}", resultadoStock.getCantidadAsignada());
        CarritoItem item = CarritoItem.crear(null, pId, resultadoStock.getCantidadAsignada(), producto.getPrecio());

        carrito.agregarItem(item);
        log.info("Item agregado al carrito");

        log.info("Guardando carrito...");
        Carrito carritoGuardado = carritoRepository.save(carrito);

        if (resultadoStock.esStockParcial()) {
            log.warn("Stock parcial asignado: {} de {} solicitadas", 
                     resultadoStock.getCantidadAsignada(), resultadoStock.getCantidadSolicitada());
            return ResultadoAgregarItem.stockParcial(carritoGuardado, resultadoStock);
        } else {
            log.info("Stock completo asignado");
            return ResultadoAgregarItem.exitoso(carritoGuardado, resultadoStock);
        }
    }

    /**
     * Resultado de agregar un item al carrito
     */
    public static class ResultadoAgregarItem {
        private final boolean exitoso;
        private final Carrito carrito;
        private final ResultadoStock resultadoStock;
        private final String mensaje;
        private final TipoResultado tipo;

        private ResultadoAgregarItem(boolean exitoso, Carrito carrito, ResultadoStock resultadoStock, 
                                   String mensaje, TipoResultado tipo) {
            this.exitoso = exitoso;
            this.carrito = carrito;
            this.resultadoStock = resultadoStock;
            this.mensaje = mensaje;
            this.tipo = tipo;
        }

        public static ResultadoAgregarItem exitoso(Carrito carrito, ResultadoStock resultadoStock) {
            return new ResultadoAgregarItem(
                true, 
                carrito, 
                resultadoStock, 
                "Item agregado exitosamente", 
                TipoResultado.EXITOSO
            );
        }

        public static ResultadoAgregarItem stockParcial(Carrito carrito, ResultadoStock resultadoStock) {
            return new ResultadoAgregarItem(
                true, 
                carrito, 
                resultadoStock, 
                resultadoStock.getMensaje(), 
                TipoResultado.STOCK_PARCIAL
            );
        }

        public static ResultadoAgregarItem sinStock(Long clienteId, Long productoId, Integer cantidadSolicitada, String mensaje) {
            return new ResultadoAgregarItem(
                false, 
                null, 
                ResultadoStock.sinStock(cantidadSolicitada), 
                mensaje, 
                TipoResultado.SIN_STOCK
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
            SIN_STOCK
        }
    }
}
