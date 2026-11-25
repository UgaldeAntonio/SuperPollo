package com.superpollo;

import com.superpollo.servicio.CarritoService;
import com.superpollo.servicio.VentaService;
import java.math.BigDecimal;
import java.sql.SQLException;

public class PruebaRollback {

    public static void main(String[] args) {

        CarritoService carrito = new CarritoService();
        VentaService servicio = new VentaService();

        carrito.agregarProducto(
            1, 2, new BigDecimal("85.00")
        );

        carrito.agregarProducto(
            3, 100, new BigDecimal("30.00")
        );

        try {

            servicio.confirmarVenta(
                1, carrito, new BigDecimal("3500.00")
            );

            System.out.println("FALLO: La venta no debio realizarse");

        } catch (SQLException e) {

            System.out.println("Venta rechazada: " + e.getMessage());

            System.out.println(
                "Carrito vacio: " + carrito.estaVacio()
            );
        }
    }
}