package com.superpollo;

import com.superpollo.servicio.CarritoService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class CarritoServiceTest {

    private CarritoService carrito;

    @BeforeEach
    void prepararCarrito() {
        carrito = new CarritoService();
    }

    @Test
    void carritoInicialmenteVacio() {

        assertTrue(carrito.estaVacio());
    }

    @Test
    void agregarProductoCorrectamente() {

        carrito.agregarProducto(
            1, 2, new BigDecimal("85.00")
        );

        assertFalse(carrito.estaVacio());

        assertEquals(1, carrito.getDetalles().size());

        assertEquals(
            2, carrito.getDetalles().get(0).getCantidad()
        );
    }

    @Test
    void calcularTotalCorrectamente() {

        carrito.agregarProducto(
            1, 2, new BigDecimal("85.00")
        );

        carrito.agregarCombo(
            1, 1, new BigDecimal("250.00")
        );

        assertEquals(
            new BigDecimal("420.00"),
            carrito.calcularTotal()
        );
    }

    @Test
    void agregarComboCorrectamente() {

        carrito.agregarCombo(
            1, 1, new BigDecimal("250.00")
        );

        assertEquals(1, carrito.getDetalles().size());

        assertEquals(
            new BigDecimal("250.00"),
            carrito.calcularTotal()
        );
    }

    @Test
    void eliminarArticuloCorrectamente() {

        carrito.agregarProducto(
            1, 1, new BigDecimal("85.00")
        );

        carrito.agregarProducto(
            1, 1, new BigDecimal("85.00")
        );

        carrito.eliminarDetalle(0);

        assertEquals(1, carrito.getDetalles().size());

        assertEquals(
            new BigDecimal("85.00"),
            carrito.calcularTotal()
        );
    }

    @Test
    void vaciarCarritoCorrectamente() {

        carrito.agregarProducto(
            1, 2, new BigDecimal("85.00")
        );

        carrito.vaciarCarrito();

        assertTrue(carrito.estaVacio());
    }

    @Test
    void rechazarCantidadInvalida() {

        assertThrows(
            IllegalArgumentException.class,
            () -> carrito.agregarProducto(
                1, 0, new BigDecimal("85.00")
            )
        );

        assertTrue(carrito.estaVacio());
    }

}