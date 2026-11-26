package com.superpollo.servicio;

import com.superpollo.modelo.DetalleVenta;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CarritoService {

    private final List<DetalleVenta> detalles = new ArrayList<>();

    public void agregarProducto(int idProducto, int cantidad,
                                BigDecimal precioUnitario) {

        if (idProducto <= 0) {
            throw new IllegalArgumentException("Producto no válido");
        }

        DetalleVenta detalle = new DetalleVenta(
            idProducto, null, cantidad, precioUnitario
        );

        detalles.add(detalle);
    }

    public void agregarCombo(int idCombo, int cantidad,
                             BigDecimal precioUnitario) {

        if (idCombo <= 0) {
            throw new IllegalArgumentException("Combo no válido");
        }

        DetalleVenta detalle = new DetalleVenta(
            null, idCombo, cantidad, precioUnitario
        );

        detalles.add(detalle);
    }

    public void eliminarProducto(int idProducto) {
        detalles.removeIf(detalle ->
            detalle.getIdProducto() != null
            && detalle.getIdProducto() == idProducto
        );
    }

    public void eliminarCombo(int idCombo) {
        detalles.removeIf(detalle ->
            detalle.getIdCombo() != null
            && detalle.getIdCombo() == idCombo
        );
    }
    public void eliminarDetalle(int indice) {

        if (indice < 0 || indice >= detalles.size()) {
            throw new IllegalArgumentException(
                "Articulo no valido"
            );
        }

        detalles.remove(indice);
    }
    public BigDecimal calcularTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (DetalleVenta detalle : detalles) {
            total = total.add(detalle.getSubtotal());
        }

        return total;
    }

    public List<DetalleVenta> getDetalles() {
        return List.copyOf(detalles);
    }

    public boolean estaVacio() {
        return detalles.isEmpty();
    }

    public void vaciarCarrito() {
        detalles.clear();
    }
    
}