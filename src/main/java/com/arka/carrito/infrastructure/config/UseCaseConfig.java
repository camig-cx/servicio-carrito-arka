package com.arka.carrito.infrastructure.config;

import com.arka.carrito.domain.ports.output.CarritoRepository;
import com.arka.carrito.domain.usecases.AgregarItemAlCarritoUseCase;
import com.arka.carrito.domain.usecases.EliminarItemDelCarritoUseCase;
import com.arka.carrito.domain.usecases.ObtenerCarritoUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public AgregarItemAlCarritoUseCase agregarItemAlCarritoUseCase(CarritoRepository carritoRepository) {
        return new AgregarItemAlCarritoUseCase(carritoRepository);
    }

    @Bean
    public ObtenerCarritoUseCase obtenerCarritoUseCase(CarritoRepository carritoRepository) {
        return new ObtenerCarritoUseCase(carritoRepository);
    }

    @Bean
    public EliminarItemDelCarritoUseCase eliminarItemDelCarritoUseCase(CarritoRepository carritoRepository) {
        return new EliminarItemDelCarritoUseCase(carritoRepository);
    }

    // El CarritoMapper será creado automáticamente por MapStruct como un bean de Spring
    // gracias a @Mapper(componentModel = "spring")
}