package com.superpollo;

import com.superpollo.modelo.Venta;
import com.superpollo.servicio.CarritoService;
import com.superpollo.servicio.VentaService;
import java.math.BigDecimal;
import java.sql.SQLException;

public class PruebaVenta {

    public static void main(String[] args) {

        CarritoService carrito = new CarritoService();
        VentaService servicio = new VentaService();

        try {

            carrito.agregarProducto(
                1, 2, new BigDecimal("85.00")
            );

            carrito.agregarCombo(
                1, 1, new BigDecimal("250.00")
            );

            Venta venta = servicio.confirmarVenta(
                1, carrito, new BigDecimal("500.00")
            );

            System.out.println("Venta registrada correctamente");
            System.out.println("ID: " + venta.getIdVenta());
            System.out.println("Folio: " + venta.getFolioTicket());
            System.out.println("Total: $" + venta.getTotal());
            System.out.println("Efectivo: $" + venta.getEfectivoRecibido());
            System.out.println("Cambio: $" + venta.getCambio());
            System.out.println("Estado: " + venta.getEstado());
            System.out.println("Carrito vacio: " + carrito.estaVacio());

        } catch (SQLException | IllegalArgumentException e) {

            System.out.println("Error: " + e.getMessage());
            System.out.println("Carrito vacio: " + carrito.estaVacio());
        }
    }
}