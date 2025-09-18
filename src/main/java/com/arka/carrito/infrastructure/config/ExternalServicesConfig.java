package com.arka.carrito.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Configuración para clientes HTTP externos
 */
@Configuration
public class ExternalServicesConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
