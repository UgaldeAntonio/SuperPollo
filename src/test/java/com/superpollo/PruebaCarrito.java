package com.superpollo;

import com.superpollo.servicio.CarritoService;
import java.math.BigDecimal;

public class PruebaCarrito {

    public static void main(String[] args) {

        CarritoService carrito = new CarritoService();

        carrito.agregarProducto(1, 2, new BigDecimal("85.00"));
        carrito.agregarProducto(2, 3, new BigDecimal("25.00"));
        carrito.agregarCombo(1, 1, new BigDecimal("250.00"));

        System.out.println("Total: $" + carrito.calcularTotal());

        carrito.eliminarProducto(2);

        System.out.println("Sin helados: $" 
            + carrito.calcularTotal());

        carrito.eliminarCombo(1);

        System.out.println("Sin combo: $" 
            + carrito.calcularTotal());

        carrito.vaciarCarrito();

        System.out.println("Carrito vacio: " 
            + carrito.estaVacio());
    }
}