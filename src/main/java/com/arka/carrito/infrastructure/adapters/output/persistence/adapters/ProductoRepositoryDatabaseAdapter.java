package com.arka.carrito.infrastructure.adapters.output.persistence.adapters;

import com.arka.carrito.domain.ports.output.ProductoRepository;
import com.arka.carrito.domain.valueobjects.ProductoId;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Implementación que consulta directamente la tabla productos
 * de la base de datos arka_core.
 * 
 * Utiliza el esquema real: producto_id, precio_unitario, activo, etc.
 * NO ES PRIMARY - se usa vía el HybridAdapter
 */
@Component
@Slf4j
public class ProductoRepositoryDatabaseAdapter implements ProductoRepository {

    private final JdbcTemplate jdbcTemplate;

    public ProductoRepositoryDatabaseAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        log.info("✅ ProductoRepositoryDatabaseAdapter inicializado - Consulta directa a arka_core");
    }

    @Override
    public Optional<BigDecimal> obtenerPrecioProducto(ProductoId productoId) {
        try {
            String sql = """
                SELECT precio_unitario 
                FROM productos 
                WHERE producto_id = ? AND activo = 1
                """;
            
            log.debug("🔍 Ejecutando query para obtener precio: {}", sql);
            log.debug("🔍 Parámetro producto_id: {}", productoId.value());
            
            BigDecimal precio = jdbcTemplate.queryForObject(
                sql, 
                BigDecimal.class, 
                productoId.value()
            );
            
            log.info("💰 PRECIO OBTENIDO desde BD arka_core para producto {}: ${} (tipo: {})", 
                     productoId.value(), precio, precio != null ? precio.getClass().getSimpleName() : "null");
            
            if (precio != null) {
                log.debug("💰 Precio detallado - Valor: {}, Escala: {}, Precisión: {}", 
                         precio.toPlainString(), precio.scale(), precio.precision());
            }
            
            return Optional.ofNullable(precio);
            
        } catch (Exception e) {
            log.error("💥 ERROR obteniendo precio del producto {} desde BD: {}", 
                    productoId.value(), e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public boolean existeProducto(ProductoId productoId) {
        try {
            String sql = """
                SELECT COUNT(*) 
                FROM productos 
                WHERE producto_id = ?
                """;
            
            log.debug("🔍 Verificando existencia de producto: {}", productoId.value());
            
            Integer count = jdbcTemplate.queryForObject(
                sql, 
                Integer.class, 
                productoId.value()
            );
            
            boolean existe = count != null && count > 0;
            log.debug("🔍 Producto {} existe en BD: {} (count: {})", productoId.value(), existe, count);
            return existe;
            
        } catch (Exception e) {
            log.error("💥 ERROR verificando existencia del producto {} desde BD: {}", 
                    productoId.value(), e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Optional<ProductoInfo> obtenerProducto(ProductoId productoId) {
        try {
            String sql = """
                SELECT 
                    producto_id, 
                    nombre, 
                    precio_unitario, 
                    activo,
                    stock,
                    descripcion
                FROM productos 
                WHERE producto_id = ?
                """;
            
            log.debug("🔍 Ejecutando query para obtener producto completo: {}", sql);
            log.debug("🔍 Parámetro producto_id: {}", productoId.value());
            
            return jdbcTemplate.query(sql, rs -> {
                if (rs.next()) {
                    boolean activo = rs.getInt("activo") == 1; // TINYINT(1) -> boolean
                    BigDecimal precioFromDB = rs.getBigDecimal("precio_unitario");
                    
                    log.info("📦 PRODUCTO OBTENIDO desde BD arka_core:");
                    log.info("    - ID: {}", rs.getLong("producto_id"));
                    log.info("    - Nombre: {}", rs.getString("nombre"));
                    log.info("    - Precio BD Raw: {} (tipo: {})", precioFromDB, precioFromDB != null ? precioFromDB.getClass().getSimpleName() : "null");
                    log.info("    - Precio Plain String: {}", precioFromDB != null ? precioFromDB.toPlainString() : "null");
                    log.info("    - Stock: {}", rs.getInt("stock"));
                    log.info("    - Activo: {}", activo);
                    
                    ProductoInfo info = new ProductoInfo(
                        productoId,
                        rs.getString("nombre"),
                        precioFromDB,
                        activo
                    );
                    
                    log.info("✅ ProductoInfo creado - Precio final: {}", info.getPrecio());
                    return Optional.of(info);
                }
                
                log.warn("❌ Producto {} no encontrado en BD arka_core", productoId.value());
                return Optional.empty();
            }, productoId.value());
            
        } catch (Exception e) {
            log.error("💥 ERROR obteniendo producto {} desde BD arka_core: {}", 
                    productoId.value(), e.getMessage(), e);
            return Optional.empty();
        }
    }

    /**
     * Método adicional para obtener información completa con stock
     */
    public Optional<ProductoCompleto> obtenerProductoCompleto(ProductoId productoId) {
        try {
            String sql = """
                SELECT 
                    p.producto_id,
                    p.nombre,
                    p.descripcion,
                    p.precio_unitario,
                    p.precio_mayor,
                    p.stock,
                    p.activo,
                    p.codigo,
                    p.medidas,
                    p.peso,
                    p.dimensiones
                FROM productos p
                WHERE p.producto_id = ?
                """;
            
            return jdbcTemplate.query(sql, rs -> {
                if (rs.next()) {
                    boolean activo = rs.getInt("activo") == 1;
                    
                    ProductoCompleto producto = new ProductoCompleto(
                        rs.getLong("producto_id"),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        rs.getBigDecimal("precio_unitario"),
                        rs.getBigDecimal("precio_mayor"),
                        rs.getInt("stock"),
                        activo,
                        rs.getString("codigo"),
                        rs.getString("medidas"),
                        rs.getBigDecimal("peso"),
                        rs.getString("dimensiones")
                    );
                    
                    log.debug("📋 Producto completo obtenido: {}", producto);
                    return Optional.of(producto);
                }
                return Optional.empty();
            }, productoId.value());
            
        } catch (Exception e) {
            log.error("💥 Error obteniendo producto completo {}: {}", productoId.value(), e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Clase interna para información completa del producto
     */
    public static class ProductoCompleto {
        private final Long productoId;
        private final String nombre;
        private final String descripcion;
        private final BigDecimal precioUnitario;
        private final BigDecimal precioMayor;
        private final Integer stock;
        private final boolean activo;
        private final String codigo;
        private final String medidas;
        private final BigDecimal peso;
        private final String dimensiones;
        
        public ProductoCompleto(Long productoId, String nombre, String descripcion, 
                              BigDecimal precioUnitario, BigDecimal precioMayor, 
                              Integer stock, boolean activo, String codigo,
                              String medidas, BigDecimal peso, String dimensiones) {
            this.productoId = productoId;
            this.nombre = nombre;
            this.descripcion = descripcion;
            this.precioUnitario = precioUnitario;
            this.precioMayor = precioMayor;
            this.stock = stock;
            this.activo = activo;
            this.codigo = codigo;
            this.medidas = medidas;
            this.peso = peso;
            this.dimensiones = dimensiones;
        }

        // Getters
        public Long getProductoId() { return productoId; }
        public String getNombre() { return nombre; }
        public String getDescripcion() { return descripcion; }
        public BigDecimal getPrecioUnitario() { return precioUnitario; }
        public BigDecimal getPrecioMayor() { return precioMayor; }
        public Integer getStock() { return stock; }
        public boolean isActivo() { return activo; }
        public String getCodigo() { return codigo; }
        public String getMedidas() { return medidas; }
        public BigDecimal getPeso() { return peso; }
        public String getDimensiones() { return dimensiones; }

        @Override
        public String toString() {
            return String.format("ProductoCompleto{id=%d, nombre='%s', precio=$%s, stock=%d, activo=%s}", 
                               productoId, nombre, precioUnitario, stock, activo);
        }
    }
}
