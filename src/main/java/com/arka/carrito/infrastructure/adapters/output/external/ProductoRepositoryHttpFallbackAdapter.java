package com.arka.carrito.infrastructure.adapters.output.external;

import com.arka.carrito.domain.exceptions.ProductoNoDisponibleException;
import com.arka.carrito.domain.ports.output.ProductoRepository;
import com.arka.carrito.domain.valueobjects.ProductoId;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Adaptador SECUNDARIO para obtener información de productos desde el servicio externo 
 * de inventario vía HTTP REST.
 * 
 * Actúa como FALLBACK cuando la consulta directa a BD falla.
 * Se habilita con: arka.services.inventario.http.fallback.enabled=true
 * NO ES PRIMARY - se usa vía el HybridAdapter
 */
@Component("productoRepositoryHttpFallback")
@ConditionalOnProperty(
    name = "arka.services.inventario.http.fallback.enabled", 
    havingValue = "true", 
    matchIfMissing = true
)
@Slf4j
public class ProductoRepositoryHttpFallbackAdapter implements ProductoRepository {

    private final RestTemplate restTemplate;
    private final String inventarioServiceUrl;
    private final boolean defaultFallbackEnabled;

    public ProductoRepositoryHttpFallbackAdapter(
            @Value("${arka.services.inventario.url:http://localhost:8080}") String inventarioServiceUrl,
            @Value("${arka.services.inventario.timeout:3000}") int timeoutMs,
            @Value("${arka.services.inventario.default.fallback.enabled:true}") boolean defaultFallbackEnabled) {
        
        // Configurar RestTemplate con timeouts más cortos para fallback
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeoutMs);
        factory.setReadTimeout(timeoutMs);
        
        this.restTemplate = new RestTemplate(factory);
        this.inventarioServiceUrl = inventarioServiceUrl;
        this.defaultFallbackEnabled = defaultFallbackEnabled;
        
        log.info("🌐 ProductoRepositoryHttpFallbackAdapter inicializado como FALLBACK - URL: {}", inventarioServiceUrl);
    }

    @Override
    public Optional<BigDecimal> obtenerPrecioProducto(ProductoId productoId) {
        return obtenerProducto(productoId)
                .map(ProductoInfo::getPrecio);
    }

    @Override
    public boolean existeProducto(ProductoId productoId) {
        return obtenerProducto(productoId).isPresent();
    }

    @Override
    public Optional<ProductoInfo> obtenerProducto(ProductoId productoId) {
        try {
            String url = inventarioServiceUrl + "/api/v1/productos/" + productoId.value();
            log.debug("🌐 [FALLBACK] Consultando inventario-service: {}", url);
            
            ProductoResponse response = restTemplate.getForObject(url, ProductoResponse.class);
            
            if (response != null) {
                // Validar que el producto esté activo
                if (!response.isActivo()) {
                    log.warn("❌ [FALLBACK] Producto {} inactivo desde inventario-service", productoId.value());
                    throw new ProductoNoDisponibleException(
                        productoId.value(), 
                        "Producto inactivo (HTTP)"
                    );
                }
                
                ProductoInfo info = new ProductoInfo(
                    productoId,
                    response.getNombre(),
                    response.getPrecio(),
                    response.isActivo()
                );
                
                log.debug("✅ [FALLBACK] Información obtenida desde inventario-service para producto {}: {} - ${}", 
                         productoId.value(), response.getNombre(), response.getPrecio());
                return Optional.of(info);
            }
            
            log.warn("❌ [FALLBACK] Producto {} no encontrado en inventario-service", productoId.value());
            return Optional.empty();
            
        } catch (RestClientException e) {
            log.error("💥 [FALLBACK] Error consultando inventario-service para producto {}: {}", 
                     productoId.value(), e.getMessage());
            
            if (defaultFallbackEnabled) {
                return usarFallbackPorDefecto(productoId);
            } else {
                throw new ProductoNoDisponibleException(
                    productoId.value(), 
                    "Servicio de inventario no disponible y fallback deshabilitado"
                );
            }
        }
    }

    /**
     * Último recurso cuando tanto BD como HTTP fallan
     */
    private Optional<ProductoInfo> usarFallbackPorDefecto(ProductoId productoId) {
        log.warn("⚠️ [FALLBACK-DEFAULT] Usando precio por defecto para producto: {}", productoId.value());
        
        ProductoInfo defaultInfo = new ProductoInfo(
            productoId,
            "Producto " + productoId.value() + " (Fallback)",
            new BigDecimal("99.99"), // Precio por defecto
            true
        );
        
        return Optional.of(defaultInfo);
    }

    /**
     * DTO para la respuesta del servicio de inventario
     * Mapea con la estructura que devuelve http://localhost:8080/api/v1/productos/27
     */
    private static class ProductoResponse {
        private Long id;
        private String nombre;
        private String descripcion;
        private BigDecimal precio;
        private Integer stock;
        private boolean activo;
        private String categoriaNombre;
        private String marcaNombre;

        // Constructors
        public ProductoResponse() {}

        // Getters y Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        
        public String getDescripcion() { return descripcion; }
        public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
        
        public BigDecimal getPrecio() { return precio; }
        public void setPrecio(BigDecimal precio) { this.precio = precio; }
        
        public Integer getStock() { return stock; }
        public void setStock(Integer stock) { this.stock = stock; }
        
        public boolean isActivo() { return activo; }
        public void setActivo(boolean activo) { this.activo = activo; }
        
        public String getCategoriaNombre() { return categoriaNombre; }
        public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }
        
        public String getMarcaNombre() { return marcaNombre; }
        public void setMarcaNombre(String marcaNombre) { this.marcaNombre = marcaNombre; }
    }
}
