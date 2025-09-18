package com.arka.carrito.domain.valueobjects;

import java.util.Objects;

/**
 * Value Object para representar el resultado de una operación de stock
 */
public final class ResultadoStock {
    private final boolean exitoso;
    private final Integer cantidadSolicitada;
    private final Integer cantidadDisponible;
    private final Integer cantidadAsignada;
    private final String mensaje;
    private final TipoMensajeStock tipo;

    private ResultadoStock(boolean exitoso, Integer cantidadSolicitada, Integer cantidadDisponible, 
                          Integer cantidadAsignada, String mensaje, TipoMensajeStock tipo) {
        this.exitoso = exitoso;
        this.cantidadSolicitada = cantidadSolicitada;
        this.cantidadDisponible = cantidadDisponible;
        this.cantidadAsignada = cantidadAsignada;
        this.mensaje = mensaje;
        this.tipo = tipo;
    }

    /**
     * Stock disponible completo
     */
    public static ResultadoStock stockCompleto(Integer cantidadSolicitada) {
        return new ResultadoStock(
            true,
            cantidadSolicitada,
            cantidadSolicitada,
            cantidadSolicitada,
            "Stock disponible",
            TipoMensajeStock.STOCK_DISPONIBLE
        );
    }

    /**
     * Stock parcial disponible
     */
    public static ResultadoStock stockParcial(Integer cantidadSolicitada, Integer cantidadDisponible) {
        return new ResultadoStock(
            true,
            cantidadSolicitada,
            cantidadDisponible,
            cantidadDisponible,
            String.format("Solo %d unidades disponibles de %d solicitadas", cantidadDisponible, cantidadSolicitada),
            TipoMensajeStock.STOCK_LIMITADO
        );
    }

    /**
     * Sin stock disponible
     */
    public static ResultadoStock sinStock(Integer cantidadSolicitada) {
        return new ResultadoStock(
            false,
            cantidadSolicitada,
            0,
            0,
            "Sin stock disponible",
            TipoMensajeStock.SIN_STOCK
        );
    }

    /**
     * Stock liberado exitosamente
     */
    public static ResultadoStock stockLiberado(Integer cantidadLiberada) {
        return new ResultadoStock(
            true,
            cantidadLiberada,
            cantidadLiberada,
            cantidadLiberada,
            String.format("Stock liberado: %d unidades", cantidadLiberada),
            TipoMensajeStock.STOCK_LIBERADO
        );
    }

    // Getters
    public boolean isExitoso() { return exitoso; }
    public Integer getCantidadSolicitada() { return cantidadSolicitada; }
    public Integer getCantidadDisponible() { return cantidadDisponible; }
    public Integer getCantidadAsignada() { return cantidadAsignada; }
    public String getMensaje() { return mensaje; }
    public TipoMensajeStock getTipo() { return tipo; }

    public boolean esStockParcial() {
        return exitoso && cantidadAsignada < cantidadSolicitada;
    }

    public boolean esSinStock() {
        return !exitoso || cantidadAsignada == 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ResultadoStock that = (ResultadoStock) o;
        return exitoso == that.exitoso &&
                Objects.equals(cantidadSolicitada, that.cantidadSolicitada) &&
                Objects.equals(cantidadDisponible, that.cantidadDisponible) &&
                Objects.equals(cantidadAsignada, that.cantidadAsignada) &&
                Objects.equals(mensaje, that.mensaje) &&
                tipo == that.tipo;
    }

    @Override
    public int hashCode() {
        return Objects.hash(exitoso, cantidadSolicitada, cantidadDisponible, cantidadAsignada, mensaje, tipo);
    }

    @Override
    public String toString() {
        return String.format("ResultadoStock{exitoso=%s, solicitada=%d, disponible=%d, asignada=%d, mensaje='%s', tipo=%s}",
                exitoso, cantidadSolicitada, cantidadDisponible, cantidadAsignada, mensaje, tipo);
    }
}
