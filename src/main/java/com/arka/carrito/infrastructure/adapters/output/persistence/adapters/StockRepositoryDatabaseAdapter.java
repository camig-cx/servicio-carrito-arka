package com.arka.carrito.infrastructure.adapters.output.persistence.adapters;

import com.arka.carrito.domain.ports.output.StockRepository;
import com.arka.carrito.domain.valueobjects.ProductoId;
import com.arka.carrito.domain.valueobjects.ResultadoStock;
import com.arka.carrito.domain.valueobjects.Stock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Implementación de StockRepository que maneja stock directamente en la tabla productos
 */
@Component
@Slf4j
public class StockRepositoryDatabaseAdapter implements StockRepository {

    private final JdbcTemplate jdbcTemplate;

    public StockRepositoryDatabaseAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        log.info("StockRepositoryDatabaseAdapter inicializado - Gestión de stock en tabla productos");
    }

    @Override
    public Optional<Stock> obtenerStock(ProductoId productoId) {
        try {
            String sql = """
                SELECT stock 
                FROM productos 
                WHERE producto_id = ? AND activo = 1
                """;
            
            Integer stockValue = jdbcTemplate.queryForObject(sql, Integer.class, productoId.value());
            
            if (stockValue != null) {
                Stock stock = new Stock(stockValue);
                log.debug("Stock obtenido para producto {}: {}", productoId.value(), stockValue);
                return Optional.of(stock);
            }
            
            log.warn("Producto {} no encontrado o inactivo", productoId.value());
            return Optional.empty();
            
        } catch (DataAccessException e) {
            log.error("Error obteniendo stock para producto {}: {}", productoId.value(), e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    @Transactional
    public ResultadoStock reservarStock(ProductoId productoId, Integer cantidad) {
        try {
            log.info("RESERVANDO STOCK - Producto: {}, Cantidad: {}", productoId.value(), cantidad);
            
            // 1. Obtener stock actual con bloqueo pesimista
            String selectSql = """
                SELECT stock 
                FROM productos 
                WHERE producto_id = ? AND activo = 1 
                FOR UPDATE
                """;
            
            Integer stockActual = jdbcTemplate.queryForObject(selectSql, Integer.class, productoId.value());
            
            if (stockActual == null) {
                log.warn("Producto {} no encontrado para reservar stock", productoId.value());
                return ResultadoStock.sinStock(cantidad);
            }
            
            log.debug("Stock actual antes de reservar: {}", stockActual);
            
            // 2. Verificar disponibilidad
            if (stockActual == 0) {
                log.warn("Sin stock disponible para producto {}", productoId.value());
                return ResultadoStock.sinStock(cantidad);
            }
            
            // 3. Determinar cantidad a asignar
            Integer cantidadAAsignar = Math.min(cantidad, stockActual);
            Integer nuevoStock = stockActual - cantidadAAsignar;
            
            // 4. Actualizar stock en BD
            String updateSql = """
                UPDATE productos 
                SET stock = ? 
                WHERE producto_id = ? AND activo = 1
                """;
            
            int filasAfectadas = jdbcTemplate.update(updateSql, nuevoStock, productoId.value());
            
            if (filasAfectadas > 0) {
                log.info("Stock reservado exitosamente - Producto: {}, Cantidad asignada: {}, Stock restante: {}", 
                         productoId.value(), cantidadAAsignar, nuevoStock);
                
                if (cantidadAAsignar < cantidad) {
                    return ResultadoStock.stockParcial(cantidad, cantidadAAsignar);
                } else {
                    return ResultadoStock.stockCompleto(cantidad);
                }
            } else {
                log.error("No se pudo actualizar el stock para producto {}", productoId.value());
                return ResultadoStock.sinStock(cantidad);
            }
            
        } catch (DataAccessException e) {
            log.error("Error reservando stock para producto {}: {}", productoId.value(), e.getMessage());
            return ResultadoStock.sinStock(cantidad);
        }
    }

    @Override
    @Transactional
    public ResultadoStock liberarStock(ProductoId productoId, Integer cantidad) {
        try {
            log.info("LIBERANDO STOCK - Producto: {}, Cantidad: {}", productoId.value(), cantidad);
            
            String sql = """
                UPDATE productos 
                SET stock = stock + ? 
                WHERE producto_id = ? AND activo = 1
                """;
            
            int filasAfectadas = jdbcTemplate.update(sql, cantidad, productoId.value());
            
            if (filasAfectadas > 0) {
                log.info("Stock liberado exitosamente - Producto: {}, Cantidad: {}", productoId.value(), cantidad);
                return ResultadoStock.stockLiberado(cantidad);
            } else {
                log.error("No se pudo liberar stock para producto {}", productoId.value());
                return ResultadoStock.sinStock(cantidad);
            }
            
        } catch (DataAccessException e) {
            log.error("Error liberando stock para producto {}: {}", productoId.value(), e.getMessage());
            return ResultadoStock.sinStock(cantidad);
        }
    }

    @Override
    @Transactional
    public boolean actualizarStock(ProductoId productoId, Integer nuevoStock) {
        try {
            String sql = """
                UPDATE productos 
                SET stock = ? 
                WHERE producto_id = ? AND activo = 1
                """;
            
            int filasAfectadas = jdbcTemplate.update(sql, nuevoStock, productoId.value());
            boolean exitoso = filasAfectadas > 0;
            
            if (exitoso) {
                log.debug("Stock actualizado para producto {}: {}", productoId.value(), nuevoStock);
            } else {
                log.warn("No se pudo actualizar stock para producto {}", productoId.value());
            }
            
            return exitoso;
            
        } catch (DataAccessException e) {
            log.error("Error actualizando stock para producto {}: {}", productoId.value(), e.getMessage());
            return false;
        }
    }

    @Override
    public boolean verificarDisponibilidad(ProductoId productoId, Integer cantidadRequerida) {
        try {
            String sql = """
                SELECT stock 
                FROM productos 
                WHERE producto_id = ? AND activo = 1
                """;
            
            Integer stockActual = jdbcTemplate.queryForObject(sql, Integer.class, productoId.value());
            
            boolean disponible = stockActual != null && stockActual >= cantidadRequerida;
            log.debug("Verificación de disponibilidad - Producto: {}, Requerido: {}, Disponible: {}, Resultado: {}", 
                     productoId.value(), cantidadRequerida, stockActual, disponible);
            
            return disponible;
            
        } catch (DataAccessException e) {
            log.error("Error verificando disponibilidad para producto {}: {}", productoId.value(), e.getMessage());
            return false;
        }
    }

    @Override
    public Optional<ProductoConStock> obtenerProductoConStock(ProductoId productoId) {
        try {
            String sql = """
                SELECT producto_id, nombre, stock, activo 
                FROM productos 
                WHERE producto_id = ?
                """;
            
            return jdbcTemplate.query(sql, rs -> {
                if (rs.next()) {
                    boolean activo = rs.getInt("activo") == 1;
                    Stock stock = new Stock(rs.getInt("stock"));
                    
                    ProductoConStock producto = new ProductoConStock(
                        productoId,
                        rs.getString("nombre"),
                        stock,
                        activo
                    );
                    
                    log.debug("Producto con stock obtenido: {}", producto);
                    return Optional.of(producto);
                }
                return Optional.empty();
            }, productoId.value());
            
        } catch (DataAccessException e) {
            log.error("Error obteniendo producto con stock para {}: {}", productoId.value(), e.getMessage());
            return Optional.empty();
        }
    }
}
