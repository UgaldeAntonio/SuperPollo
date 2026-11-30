package com.superpollo;

import com.superpollo.modelo.Venta;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class VentaTest {

    @Test
    void calcularCambioCorrectamente() {

        Venta venta = new Venta(
            1,
            new BigDecimal("420.00"),
            new BigDecimal("500.00")
        );

        assertEquals(
            new BigDecimal("80.00"),
            venta.getCambio()
        );
    }

    @Test
    void calcularCambioConPagoExacto() {

        Venta venta = new Venta(
            1,
            new BigDecimal("420.00"),
            new BigDecimal("420.00")
        );

        assertEquals(
            new BigDecimal("0.00"),
            venta.getCambio()
        );
    }

    @Test
    void generarFoliosDiferentes() {

        Venta venta1 = new Venta(
            1,
            new BigDecimal("85.00"),
            new BigDecimal("100.00")
        );

        Venta venta2 = new Venta(
            1,
            new BigDecimal("85.00"),
            new BigDecimal("100.00")
        );

        assertNotEquals(
            venta1.getFolioTicket(),
            venta2.getFolioTicket()
        );
    }

    @Test
    void establecerDatosIniciales() {

        Venta venta = new Venta(
            1,
            new BigDecimal("85.00"),
            new BigDecimal("100.00")
        );

        assertEquals("EFECTIVO", venta.getMetodoPago());

        assertEquals("COMPLETADA", venta.getEstado());

        assertEquals(1, venta.getIdUsuario());

        assertEquals(venta.getTotal(), venta.getSubtotal());

        assertNotNull(venta.getFecha());
    }
}