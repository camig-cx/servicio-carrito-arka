package com.arka.carrito.infrastructure.adapters.output.hybrid;

import com.arka.carrito.domain.ports.output.ProductoRepository;
import com.arka.carrito.domain.valueobjects.ProductoId;
import com.arka.carrito.infrastructure.adapters.output.external.ProductoRepositoryHttpFallbackAdapter;
import com.arka.carrito.infrastructure.adapters.output.persistence.adapters.ProductoRepositoryDatabaseAdapter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Adaptador HÍBRIDO que implementa estrategia de fallback en cascada:
 * 1. Consulta BD directa (arka_core) - MÁS RÁPIDO
 * 2. Si falla, consulta HTTP (inventario-service) - BACKUP
 * 3. Si falla, usa valores por defecto - ÚLTIMO RECURSO
 */
@Component
@Primary
@Slf4j
public class ProductoRepositoryHybridAdapter implements ProductoRepository {

    private final ProductoRepositoryDatabaseAdapter databaseAdapter;
    private final ProductoRepositoryHttpFallbackAdapter httpFallbackAdapter;

    public ProductoRepositoryHybridAdapter(
            ProductoRepositoryDatabaseAdapter databaseAdapter,
            @Qualifier("productoRepositoryHttpFallback") ProductoRepositoryHttpFallbackAdapter httpFallbackAdapter) {
        this.databaseAdapter = databaseAdapter;
        this.httpFallbackAdapter = httpFallbackAdapter;
        
        log.info("🎯 ProductoRepositoryHybridAdapter inicializado - Estrategia: BD → HTTP → Default");
    }

    @Override
    public Optional<BigDecimal> obtenerPrecioProducto(ProductoId productoId) {
        log.debug("🎯 [HYBRID] Obteniendo SOLO precio para producto: {}", productoId.value());
        
        Optional<ProductoInfo> producto = obtenerProducto(productoId);
        if (producto.isPresent()) {
            BigDecimal precio = producto.get().getPrecio();
            log.info("💰 [HYBRID] Precio final obtenido: {} para producto {}", precio, productoId.value());
            return Optional.of(precio);
        }
        
        log.warn("💥 [HYBRID] No se pudo obtener precio para producto: {}", productoId.value());
        return Optional.empty();
    }

    @Override
    public boolean existeProducto(ProductoId productoId) {
        log.debug("🎯 [HYBRID] Verificando existencia de producto: {}", productoId.value());
        
        // Estrategia rápida: primero BD, luego HTTP
        boolean existeEnBD = databaseAdapter.existeProducto(productoId);
        if (existeEnBD) {
            log.debug("✅ [HYBRID] Producto {} confirmado en BD", productoId.value());
            return true;
        }
        
        log.debug("🔄 [HYBRID] Producto {} no encontrado en BD, verificando HTTP...", productoId.value());
        boolean existeEnHTTP = httpFallbackAdapter.existeProducto(productoId);
        
        if (existeEnHTTP) {
            log.debug("✅ [HYBRID] Producto {} confirmado vía HTTP", productoId.value());
        } else {
            log.warn("❌ [HYBRID] Producto {} no encontrado en BD ni HTTP", productoId.value());
        }
        
        return existeEnHTTP;
    }

    @Override
    public Optional<ProductoInfo> obtenerProducto(ProductoId productoId) {
        log.info("🎯 [HYBRID] *** INICIANDO BÚSQUEDA PRODUCTO: {} ***", productoId.value());
        
        // FASE 1: Intentar consulta directa a BD (más rápido)
        try {
            log.info("📊 [HYBRID-FASE1] Consultando BD arka_core...");
            Optional<ProductoInfo> resultadoBD = databaseAdapter.obtenerProducto(productoId);
            
            if (resultadoBD.isPresent()) {
                ProductoInfo info = resultadoBD.get();
                log.info("🚀 [HYBRID-BD] *** PRODUCTO OBTENIDO DESDE BD ***");
                log.info("    - Producto ID: {}", productoId.value());
                log.info("    - Nombre: {}", info.getNombre());
                log.info("    - Precio BD: {}", info.getPrecio());
                log.info("    - Activo: {}", info.isActivo());
                log.info("🚀 [HYBRID-BD] *** RETORNANDO DESDE BD (NO FALLBACK) ***");
                return resultadoBD;
            }
            log.warn("🔄 [HYBRID] Producto {} no encontrado en BD, intentando HTTP...", productoId.value());
        } catch (Exception e) {
            log.error("⚠️ [HYBRID-BD] ERROR en consulta BD para producto {}: {}", productoId.value(), e.getMessage());
        }
        
        // FASE 2: Fallback a consulta HTTP
        try {
            log.info("📊 [HYBRID-FASE2] Consultando HTTP inventario-service...");
            Optional<ProductoInfo> resultadoHTTP = httpFallbackAdapter.obtenerProducto(productoId);
            
            if (resultadoHTTP.isPresent()) {
                ProductoInfo info = resultadoHTTP.get();
                log.info("🌐 [HYBRID-HTTP] *** PRODUCTO OBTENIDO DESDE HTTP ***");
                log.info("    - Producto ID: {}", productoId.value());
                log.info("    - Nombre: {}", info.getNombre());
                log.info("    - Precio HTTP: {}", info.getPrecio());
                log.info("    - Activo: {}", info.isActivo());
                return resultadoHTTP;
            }
            log.warn("❌ [HYBRID] Producto {} no encontrado en HTTP tampoco", productoId.value());
        } catch (Exception e) {
            log.error("⚠️ [HYBRID-HTTP] ERROR en consulta HTTP para producto {}: {}", productoId.value(), e.getMessage());
        }
        
        // FASE 3: No encontrado en ningún lado
        log.error("💥 [HYBRID] *** PRODUCTO {} NO ENCONTRADO EN BD NI HTTP ***", productoId.value());
        return Optional.empty();
    }
}
