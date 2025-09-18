package com.arka.carrito.infrastructure.config;

import com.arka.carrito.domain.ports.output.CarritoRepository;
import com.arka.carrito.domain.ports.output.ProductoRepository;
import com.arka.carrito.domain.ports.output.StockRepository;
import com.arka.carrito.domain.usecases.ActualizarCantidadItemUseCase;
import com.arka.carrito.domain.usecases.AgregarItemAlCarritoUseCase;
import com.arka.carrito.domain.usecases.EliminarCarritoUseCase;
import com.arka.carrito.domain.usecases.EliminarItemDelCarritoUseCase;
import com.arka.carrito.domain.usecases.MarcarCarritosAbandonadosUseCase;
import com.arka.carrito.domain.usecases.ObtenerCarritoUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class UseCaseConfig {

    @Bean
    public AgregarItemAlCarritoUseCase agregarItemAlCarritoUseCase(
            CarritoRepository carritoRepository,
            ProductoRepository productoRepository,
            StockRepository stockRepository) {
        
        log.info("Configurando AgregarItemAlCarritoUseCase con gestión de stock");
        return new AgregarItemAlCarritoUseCase(carritoRepository, productoRepository, stockRepository);
    }

    @Bean
    public ObtenerCarritoUseCase obtenerCarritoUseCase(CarritoRepository carritoRepository) {
        log.info("Configurando ObtenerCarritoUseCase");
        return new ObtenerCarritoUseCase(carritoRepository);
    }

    @Bean
    public EliminarItemDelCarritoUseCase eliminarItemDelCarritoUseCase(
            CarritoRepository carritoRepository,
            StockRepository stockRepository) {
        log.info("Configurando EliminarItemDelCarritoUseCase con liberación de stock");
        return new EliminarItemDelCarritoUseCase(carritoRepository, stockRepository);
    }

    @Bean
    public ActualizarCantidadItemUseCase actualizarCantidadItemUseCase(
            CarritoRepository carritoRepository,
            StockRepository stockRepository) {
        log.info("Configurando ActualizarCantidadItemUseCase con gestión de stock");
        return new ActualizarCantidadItemUseCase(carritoRepository, stockRepository);
    }

    @Bean
    public EliminarCarritoUseCase eliminarCarritoUseCase(CarritoRepository carritoRepository) {
        log.info("Configurando EliminarCarritoUseCase");
        return new EliminarCarritoUseCase(carritoRepository);
    }

    @Bean
    public MarcarCarritosAbandonadosUseCase marcarCarritosAbandonadosUseCase(
            CarritoRepository carritoRepository,
            StockRepository stockRepository) {
        log.info("Configurando MarcarCarritosAbandonadosUseCase para procesamiento automático");
        return new MarcarCarritosAbandonadosUseCase(carritoRepository, stockRepository);
    }
}
