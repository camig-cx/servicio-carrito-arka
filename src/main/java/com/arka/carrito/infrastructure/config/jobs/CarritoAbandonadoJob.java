package com.arka.carrito.infrastructure.config.jobs;

import com.arka.carrito.domain.usecases.MarcarCarritosAbandonadosUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class CarritoAbandonadoJob {

    private final MarcarCarritosAbandonadosUseCase marcarCarritosAbandonadosUseCase;

    @Value("${carrito.abandono.minutos-inactividad:30}")
    private int minutosInactividad;

    @Scheduled(fixedDelayString = "${carrito.abandono.intervalo-ejecucion-ms:900000}")
    public void procesarCarritosAbandonados() {
        try {
            log.info("Iniciando job de carritos abandonados");
            log.info("Configuración: {} minutos de inactividad", minutosInactividad);

            MarcarCarritosAbandonadosUseCase.ResultadoAbandonarCarritos resultado = 
                marcarCarritosAbandonadosUseCase.ejecutar(minutosInactividad);

            log.info("Job completado");
            log.info("Resultado: {}", resultado);

            if (!resultado.isProcesoExitoso()) {
                log.warn("El job terminó con errores. Errores: {}", resultado.getErrores());
            }

        } catch (Exception e) {
            log.error("Error crítico ejecutando job de carritos abandonados", e);
        }
    }

    @Scheduled(cron = "${carrito.abandono.cron-diario:0 0 2 * * ?}")
    public void limpiezaDiariaCarritosAbandonados() {
        try {
            log.info("Limpieza diaria de carritos abandonados");
            
            int minutosLimpiezaDiaria = minutosInactividad * 48;
            
            MarcarCarritosAbandonadosUseCase.ResultadoAbandonarCarritos resultado = 
                marcarCarritosAbandonadosUseCase.ejecutar(minutosLimpiezaDiaria);

            log.info("Limpieza diaria completada");
            log.info("Resultado limpieza diaria: {}", resultado);

        } catch (Exception e) {
            log.error("Error en limpieza diaria de carritos abandonados", e);
        }
    }
}
