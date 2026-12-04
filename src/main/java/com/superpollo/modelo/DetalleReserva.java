package com.superpollo.modelo;

import java.math.BigDecimal;

public class DetalleReserva {

    private final int idDetalle;
    private final int idArticulo;
    private final String nombre;
    private final boolean combo;
    private final int cantidad;
    private final BigDecimal precioUnitario;

    public DetalleReserva(int idDetalle, int idArticulo,
            String nombre, boolean combo, int cantidad,
            BigDecimal precioUnitario) {

        if (idDetalle <= 0) {
            throw new IllegalArgumentException(
                    "Detalle no valido");
        }

        if (idArticulo <= 0) {
            throw new IllegalArgumentException(
                    "Articulo no valido");
        }

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "Nombre no valido");
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "Cantidad no valida");
        }

        if (precioUnitario == null
                || precioUnitario.signum() <= 0) {

            throw new IllegalArgumentException(
                    "Precio no valido");
        }

        this.idDetalle = idDetalle;
        this.idArticulo = idArticulo;
        this.nombre = nombre;
        this.combo = combo;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public int getIdDetalle() {
        return idDetalle;
    }

    public int getIdArticulo() {
        return idArticulo;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isCombo() {
        return combo;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(
                BigDecimal.valueOf(cantidad));
    }
}