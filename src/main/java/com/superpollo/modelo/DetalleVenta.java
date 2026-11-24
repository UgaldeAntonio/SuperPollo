package com.superpollo.modelo;

import java.math.BigDecimal;

public class DetalleVenta {

    private int idDetalle;
    private int idVenta;
    private Integer idProducto;
    private Integer idCombo;
    private int cantidad;
    private BigDecimal precioUnitario;

    public DetalleVenta(Integer idProducto, Integer idCombo,
                        int cantidad, BigDecimal precioUnitario) {

        if ((idProducto == null) == (idCombo == null)) {
            throw new IllegalArgumentException(
                "Debe seleccionar un producto o un combo"
            );
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException("Cantidad no válida");
        }

        if (precioUnitario == null || precioUnitario.signum() <= 0) {
            throw new IllegalArgumentException("Precio no válido");
        }

        this.idProducto = idProducto;
        this.idCombo = idCombo;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public int getIdDetalle() {
        return idDetalle;
    }

    public void setIdDetalle(int idDetalle) {
        this.idDetalle = idDetalle;
    }

    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        this.idVenta = idVenta;
    }

    public Integer getIdProducto() {
        return idProducto;
    }

    public Integer getIdCombo() {
        return idCombo;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(
            BigDecimal.valueOf(cantidad)
        );
    }
}