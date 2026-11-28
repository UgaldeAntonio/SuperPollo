package com.superpollo.modelo;

/**
 * Un renglon de la composicion de un combo:
 * cuantas unidades de un producto incluye.
 */
public class ComboDetalle {

    private int idComboDetalle;
    private final int idProducto;
    private final String nombreProducto;
    private int cantidad;

    public ComboDetalle(int idProducto, String nombreProducto,
                        int cantidad) {
        this(0, idProducto, nombreProducto, cantidad);
    }

    public ComboDetalle(int idComboDetalle, int idProducto,
                        String nombreProducto, int cantidad) {

        this.idComboDetalle = idComboDetalle;
        this.idProducto = idProducto;
        this.nombreProducto = nombreProducto;
        this.cantidad = cantidad;
    }

    public int getIdComboDetalle() {
        return idComboDetalle;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    @Override
    public String toString() {
        return cantidad + " x " + nombreProducto;
    }
}
