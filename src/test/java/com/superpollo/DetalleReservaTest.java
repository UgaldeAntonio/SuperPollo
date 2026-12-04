package com.superpollo;

import com.superpollo.modelo.DetalleReserva;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class DetalleReservaTest {

    @Test
    void calcularSubtotalProducto() {

        DetalleReserva detalle = new DetalleReserva(
                1, 1, "Pollo frito", false, 3,
                new BigDecimal("85.00"));

        assertEquals(new BigDecimal("255.00"),
                detalle.getSubtotal());
    }

    @Test
    void calcularSubtotalCombo() {

        DetalleReserva detalle = new DetalleReserva(
                1, 2, "Combo familiar", true, 2,
                new BigDecimal("250.00"));

        assertEquals(new BigDecimal("500.00"),
                detalle.getSubtotal());
    }

    @Test
    void recuperarDatosDelDetalle() {

        DetalleReserva detalle = new DetalleReserva(
                5, 2, "Combo familiar", true, 2,
                new BigDecimal("250.00"));

        assertEquals(5, detalle.getIdDetalle());
        assertEquals(2, detalle.getIdArticulo());
        assertEquals("Combo familiar", detalle.getNombre());
        assertTrue(detalle.isCombo());
        assertEquals(2, detalle.getCantidad());

        assertEquals(new BigDecimal("250.00"),
                detalle.getPrecioUnitario());
    }

    @Test
    void identificarProductoIndividual() {

        DetalleReserva detalle = new DetalleReserva(
                1, 2, "Helado", false, 1,
                new BigDecimal("25.00"));

        assertFalse(detalle.isCombo());
    }

    @Test
    void rechazarIdentificadoresInvalidos() {

        assertThrows(IllegalArgumentException.class,
                () -> new DetalleReserva(
                        0, 1, "Pollo frito", false, 1,
                        new BigDecimal("85.00")));

        assertThrows(IllegalArgumentException.class,
                () -> new DetalleReserva(
                        1, -1, "Pollo frito", false, 1,
                        new BigDecimal("85.00")));
    }

    @Test
    void rechazarNombresInvalidos() {

        for (String nombre : new String[] {null, "", " "}) {

            assertThrows(IllegalArgumentException.class,
                    () -> new DetalleReserva(
                            1, 1, nombre, false, 1,
                            new BigDecimal("85.00")));
        }
    }

    @Test
    void rechazarCantidadesInvalidas() {

        for (int cantidad : new int[] {0, -1}) {

            assertThrows(IllegalArgumentException.class,
                    () -> new DetalleReserva(
                            1, 1, "Pollo frito", false,
                            cantidad, new BigDecimal("85.00")));
        }
    }

    @Test
    void rechazarPreciosInvalidos() {

        for (BigDecimal precio : new BigDecimal[] {
                null,
                BigDecimal.ZERO,
                new BigDecimal("-85.00")}) {

            assertThrows(IllegalArgumentException.class,
                    () -> new DetalleReserva(
                            1, 1, "Pollo frito", false,
                            1, precio));
        }
    }
}