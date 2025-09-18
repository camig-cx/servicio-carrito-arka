package com.arka.carrito.application.dtos.responses;

import com.arka.carrito.domain.valueobjects.ResultadoStock;
import com.arka.carrito.domain.valueobjects.TipoMensajeStock;

import java.util.List;

/**
 * DTO de respuesta enriquecido para operaciones de carrito con información de stock
 */
public class CarritoResponseConStockDTO {
    private CarritoResponseDTO carrito;
    private List<MensajeStockDTO> mensajesStock;
    private boolean stockCompleto;

    // Constructors
    public CarritoResponseConStockDTO() {}

    public CarritoResponseConStockDTO(CarritoResponseDTO carrito, List<MensajeStockDTO> mensajesStock, boolean stockCompleto) {
        this.carrito = carrito;
        this.mensajesStock = mensajesStock;
        this.stockCompleto = stockCompleto;
    }

    // Getters y Setters
    public CarritoResponseDTO getCarrito() { return carrito; }
    public void setCarrito(CarritoResponseDTO carrito) { this.carrito = carrito; }

    public List<MensajeStockDTO> getMensajesStock() { return mensajesStock; }
    public void setMensajesStock(List<MensajeStockDTO> mensajesStock) { this.mensajesStock = mensajesStock; }

    public boolean isStockCompleto() { return stockCompleto; }
    public void setStockCompleto(boolean stockCompleto) { this.stockCompleto = stockCompleto; }

    /**
     * DTO para mensajes de stock
     */
    public static class MensajeStockDTO {
        private Long productoId;
        private String mensaje;
        private TipoMensajeStock tipo;
        private Integer cantidadSolicitada;
        private Integer cantidadAsignada;

        // Constructors
        public MensajeStockDTO() {}

        public MensajeStockDTO(Long productoId, String mensaje, TipoMensajeStock tipo, 
                             Integer cantidadSolicitada, Integer cantidadAsignada) {
            this.productoId = productoId;
            this.mensaje = mensaje;
            this.tipo = tipo;
            this.cantidadSolicitada = cantidadSolicitada;
            this.cantidadAsignada = cantidadAsignada;
        }

        public static MensajeStockDTO fromResultadoStock(Long productoId, ResultadoStock resultadoStock) {
            return new MensajeStockDTO(
                productoId,
                resultadoStock.getMensaje(),
                resultadoStock.getTipo(),
                resultadoStock.getCantidadSolicitada(),
                resultadoStock.getCantidadAsignada()
            );
        }

        // Getters y Setters
        public Long getProductoId() { return productoId; }
        public void setProductoId(Long productoId) { this.productoId = productoId; }

        public String getMensaje() { return mensaje; }
        public void setMensaje(String mensaje) { this.mensaje = mensaje; }

        public TipoMensajeStock getTipo() { return tipo; }
        public void setTipo(TipoMensajeStock tipo) { this.tipo = tipo; }

        public Integer getCantidadSolicitada() { return cantidadSolicitada; }
        public void setCantidadSolicitada(Integer cantidadSolicitada) { this.cantidadSolicitada = cantidadSolicitada; }

        public Integer getCantidadAsignada() { return cantidadAsignada; }
        public void setCantidadAsignada(Integer cantidadAsignada) { this.cantidadAsignada = cantidadAsignada; }
    }
}
