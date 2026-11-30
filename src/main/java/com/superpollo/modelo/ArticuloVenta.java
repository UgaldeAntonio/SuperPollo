package com.superpollo.modelo;

import java.math.BigDecimal;

public class ArticuloVenta {

    private final int id;
    private final String nombre;
    private final BigDecimal precio;
    private final boolean combo;
    private final String categoria;

    public ArticuloVenta(int id, String nombre,
                        BigDecimal precio, boolean combo,
                        String categoria) {

        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.combo = combo;
        this.categoria = categoria;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public boolean esCombo() {
        return combo;
    }

    @Override
    public String toString() {
        return nombre + " - $" + precio
            + (combo ? " (Combo)" : "");
    }

    public String getCategoria() {
        return categoria;
    }
}