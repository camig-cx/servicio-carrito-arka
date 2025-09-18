package com.arka.carrito.domain.usecases;

import com.arka.carrito.domain.entities.Carrito;
import com.arka.carrito.domain.entities.CarritoItem;
import com.arka.carrito.domain.ports.output.CarritoRepository;
import com.arka.carrito.domain.ports.output.StockRepository;
import com.arka.carrito.domain.valueobjects.EstadoCarrito;
import com.arka.carrito.domain.valueobjects.ResultadoStock;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
@Slf4j
public class MarcarCarritosAbandonadosUseCase {

    private final CarritoRepository carritoRepository;
    private final StockRepository stockRepository;

    @Transactional
    public ResultadoAbandonarCarritos ejecutar(int minutosInactividad) {
        log.info("Iniciando proceso de abandono de carritos");
        log.info("Buscando carritos inactivos por más de {} minutos", minutosInactividad);

        LocalDateTime fechaLimite = LocalDateTime.now().minusMinutes(minutosInactividad);
        log.debug("Fecha límite de inactividad: {}", fechaLimite);

        List<Carrito> carritosInactivos = carritoRepository.findCarritosInactivosPorTiempo(
            EstadoCarrito.ABIERTO, 
            fechaLimite
        );

        log.info("Encontrados {} carritos para marcar como abandonados", carritosInactivos.size());

        if (carritosInactivos.isEmpty()) {
            log.info("No hay carritos para abandonar");
            return ResultadoAbandonarCarritos.sinCarritos();
        }

        int carritosAbandonados = 0;
        int stockLiberado = 0;
        int errores = 0;

        for (Carrito carrito : carritosInactivos) {
            try {
                log.info("Procesando carrito abandonado: ID={}, Cliente={}, Items={}, Última actualización={}", 
                         carrito.getId() != null ? carrito.getId().value() : "NUEVO",
                         carrito.getClienteId().value(),
                         carrito.getItems().size(),
                         carrito.getFechaActualizacion());

                for (CarritoItem item : carrito.getItems()) {
                    log.debug("Liberando stock - Producto: {}, Cantidad: {}", 
                             item.getProductoId().value(), item.getCantidad());
                    
                    ResultadoStock resultado = stockRepository.liberarStock(
                        item.getProductoId(), 
                        item.getCantidad()
                    );
                    
                    if (resultado.isExitoso()) {
                        stockLiberado += item.getCantidad();
                        log.debug("Stock liberado exitosamente para producto {}", item.getProductoId().value());
                    } else {
                        log.warn("Error liberando stock para producto {}: {}", 
                                item.getProductoId().value(), resultado.getMensaje());
                    }
                }

                carrito.marcarComoAbandonado();
                carritoRepository.save(carrito);
                carritosAbandonados++;
                
                log.info("Carrito {} marcado como ABANDONADO exitosamente", 
                         carrito.getId() != null ? carrito.getId().value() : "NUEVO");

            } catch (Exception e) {
                errores++;
                log.error("Error procesando carrito {}: {}", 
                         carrito.getId() != null ? carrito.getId().value() : "NUEVO", 
                         e.getMessage(), e);
            }
        }

        log.info("Proceso de abandono completado");
        log.info("Carritos procesados: {}", carritosInactivos.size());
        log.info("Carritos abandonados: {}", carritosAbandonados);
        log.info("Stock liberado (unidades): {}", stockLiberado);
        log.info("Errores: {}", errores);

        return ResultadoAbandonarCarritos.procesado(
            carritosInactivos.size(),
            carritosAbandonados,
            stockLiberado,
            errores
        );
    }

    /**
     * Resultado del proceso de abandono de carritos
     */
    public static class ResultadoAbandonarCarritos {
        private final int carritosEvaluados;
        private final int carritosAbandonados;
        private final int stockLiberado;
        private final int errores;
        private final boolean procesoExitoso;

        private ResultadoAbandonarCarritos(int carritosEvaluados, int carritosAbandonados, 
                                         int stockLiberado, int errores, boolean procesoExitoso) {
            this.carritosEvaluados = carritosEvaluados;
            this.carritosAbandonados = carritosAbandonados;
            this.stockLiberado = stockLiberado;
            this.errores = errores;
            this.procesoExitoso = procesoExitoso;
        }

        public static ResultadoAbandonarCarritos sinCarritos() {
            return new ResultadoAbandonarCarritos(0, 0, 0, 0, true);
        }

        public static ResultadoAbandonarCarritos procesado(int evaluados, int abandonados, int stockLiberado, int errores) {
            return new ResultadoAbandonarCarritos(evaluados, abandonados, stockLiberado, errores, errores == 0);
        }

        public int getCarritosEvaluados() { return carritosEvaluados; }
        public int getCarritosAbandonados() { return carritosAbandonados; }
        public int getStockLiberado() { return stockLiberado; }
        public int getErrores() { return errores; }
        public boolean isProcesoExitoso() { return procesoExitoso; }

        @Override
        public String toString() {
            return String.format("ResultadoAbandonarCarritos{evaluados=%d, abandonados=%d, stockLiberado=%d, errores=%d, exitoso=%s}",
                               carritosEvaluados, carritosAbandonados, stockLiberado, errores, procesoExitoso);
        }
    }
}
