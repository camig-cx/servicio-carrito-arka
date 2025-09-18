package com.arka.carrito.infrastructure.adapters.input.rest.diagnostics;

import com.arka.carrito.domain.ports.output.ProductoRepository;
import com.arka.carrito.domain.valueobjects.ProductoId;
import com.arka.carrito.infrastructure.adapters.output.persistence.adapters.ProductoRepositoryDatabaseAdapter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Controller de diagnóstico específico para el problema de precios
 */
@RestController
@RequestMapping("/api/v1/diagnostics")
@RequiredArgsConstructor
@Slf4j
public class DiagnosticController {

    private final ProductoRepository productoRepositoryPrimario;  // El híbrido
    private final ProductoRepositoryDatabaseAdapter databaseAdapter;

    /**
     * Diagnóstico específico para el problema de precios del producto 27
     */
    @GetMapping("/precios/{id}")
    public ResponseEntity<Map<String, Object>> diagnosticarPrecio(@PathVariable Long id) {
        log.info("=== DIAGNÓSTICO DE PRECIOS PARA PRODUCTO {} ===", id);
        
        ProductoId productoId = new ProductoId(id);
        Map<String, Object> diagnostico = new HashMap<>();
        
        try {
            diagnostico.put("producto_id", id);
            diagnostico.put("timestamp", System.currentTimeMillis());
            
            // 1. Consulta directa a BD sin pasar por híbrido
            log.info("1. CONSULTANDO DIRECTAMENTE LA BD...");
            Optional<ProductoRepository.ProductoInfo> directoBD = databaseAdapter.obtenerProducto(productoId);
            
            if (directoBD.isPresent()) {
                ProductoRepository.ProductoInfo infoBD = directoBD.get();
                diagnostico.put("consulta_directa_bd", Map.of(
                    "encontrado", true,
                    "nombre", infoBD.getNombre(),
                    "precio_bd", infoBD.getPrecio(),
                    "precio_string", infoBD.getPrecio().toPlainString(),
                    "activo", infoBD.isActivo()
                ));
                log.info("✅ BD directa - Precio: {}", infoBD.getPrecio());
            } else {
                diagnostico.put("consulta_directa_bd", Map.of("encontrado", false));
                log.error("❌ BD directa - No encontrado");
            }
            
            // 2. Consulta vía repositorio híbrido (como lo usa el UseCase)
            log.info("2. CONSULTANDO VÍA REPOSITORIO HÍBRIDO...");
            Optional<ProductoRepository.ProductoInfo> viaHibrido = productoRepositoryPrimario.obtenerProducto(productoId);
            
            if (viaHibrido.isPresent()) {
                ProductoRepository.ProductoInfo infoHibrido = viaHibrido.get();
                diagnostico.put("consulta_via_hibrido", Map.of(
                    "encontrado", true,
                    "nombre", infoHibrido.getNombre(),
                    "precio_hibrido", infoHibrido.getPrecio(),
                    "precio_string", infoHibrido.getPrecio().toPlainString(),
                    "activo", infoHibrido.isActivo()
                ));
                log.info("✅ Híbrido - Precio: {}", infoHibrido.getPrecio());
            } else {
                diagnostico.put("consulta_via_hibrido", Map.of("encontrado", false));
                log.error("❌ Híbrido - No encontrado");
            }
            
            // 3. Comparación de precios
            if (directoBD.isPresent() && viaHibrido.isPresent()) {
                BigDecimal precioBD = directoBD.get().getPrecio();
                BigDecimal precioHibrido = viaHibrido.get().getPrecio();
                boolean coinciden = precioBD.compareTo(precioHibrido) == 0;
                
                diagnostico.put("comparacion_precios", Map.of(
                    "precio_bd", precioBD,
                    "precio_hibrido", precioHibrido,
                    "coinciden", coinciden,
                    "diferencia", precioBD.subtract(precioHibrido).abs()
                ));
                
                log.info("📊 Comparación - BD: {} vs Híbrido: {} - Coinciden: {}", 
                         precioBD, precioHibrido, coinciden);
            }
            
            // 4. Información adicional de BD
            Optional<ProductoRepositoryDatabaseAdapter.ProductoCompleto> productoCompleto = 
                databaseAdapter.obtenerProductoCompleto(productoId);
                
            if (productoCompleto.isPresent()) {
                ProductoRepositoryDatabaseAdapter.ProductoCompleto pc = productoCompleto.get();
                diagnostico.put("producto_completo_bd", Map.of(
                    "producto_id", pc.getProductoId(),
                    "codigo", pc.getCodigo(),
                    "precio_unitario", pc.getPrecioUnitario(),
                    "precio_mayor", pc.getPrecioMayor(),
                    "stock", pc.getStock(),
                    "activo", pc.isActivo()
                ));
            }
            
            return ResponseEntity.ok(diagnostico);
            
        } catch (Exception e) {
            log.error("💥 Error en diagnóstico de precios para producto {}: {}", id, e.getMessage(), e);
            diagnostico.put("error", Map.of(
                "mensaje", e.getMessage(),
                "tipo", e.getClass().getSimpleName(),
                "stack_trace", e.getStackTrace()[0].toString()
            ));
            return ResponseEntity.status(500).body(diagnostico);
        }
    }

    /**
     * Health check de la conexión a BD
     */
    @GetMapping("/health/database")
    public ResponseEntity<Map<String, Object>> healthCheckBD() {
        Map<String, Object> health = new HashMap<>();
        
        try {
            // Probar conexión básica con producto que sabemos existe
            Optional<ProductoRepository.ProductoInfo> test = databaseAdapter.obtenerProducto(new ProductoId(27L));
            
            health.put("bd_conectada", true);
            health.put("tabla_productos_accesible", true);
            health.put("producto_27_encontrado", test.isPresent());
            if (test.isPresent()) {
                health.put("precio_producto_27", test.get().getPrecio());
            }
            health.put("timestamp", System.currentTimeMillis());
            health.put("mensaje", "Conexión a BD arka_core exitosa");
            
            return ResponseEntity.ok(health);
            
        } catch (Exception e) {
            health.put("bd_conectada", false);
            health.put("error", e.getMessage());
            health.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.status(500).body(health);
        }
    }
}
