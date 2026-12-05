package com.superpollo;

import com.superpollo.modelo.Venta;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class VentaTest {

    @Test
    void calcularCambioCorrectamente() {

        Venta venta = new Venta(
                1,
                new BigDecimal("420.00"),
                new BigDecimal("500.00"));

        assertEquals(new BigDecimal("80.00"),
                venta.getCambio());
    }

    @Test
    void calcularCambioConPagoExacto() {

        Venta venta = new Venta(
                1,
                new BigDecimal("420.00"),
                new BigDecimal("420.00"));

        assertEquals(new BigDecimal("0.00"),
                venta.getCambio());
    }

    @Test
    void generarFoliosDiferentes() {

        Venta venta1 = new Venta(
                1,
                new BigDecimal("85.00"),
                new BigDecimal("100.00"));

        Venta venta2 = new Venta(
                1,
                new BigDecimal("85.00"),
                new BigDecimal("100.00"));

        assertNotEquals(
                venta1.getFolioTicket(),
                venta2.getFolioTicket());
    }

    @Test
    void establecerDatosIniciales() {

        Venta venta = new Venta(
                1,
                new BigDecimal("85.00"),
                new BigDecimal("100.00"));

        assertEquals("EFECTIVO", venta.getMetodoPago());
        assertEquals("COMPLETADA", venta.getEstado());
        assertEquals(1, venta.getIdUsuario());
        assertEquals(venta.getTotal(), venta.getSubtotal());
        assertNotNull(venta.getFecha());
    }

    @Test
    void asociarCajaYReserva() {

        Venta venta = new Venta(
                2, 3, 15,
                new BigDecimal("170.00"),
                new BigDecimal("200.00"));

        assertEquals(2, venta.getIdUsuario());
        assertEquals(3, venta.getIdCaja());
        assertEquals(15, venta.getIdReserva());
    }

    @Test
    void asignarIdentificadorDeVenta() {

        Venta venta = new Venta(
                1, 1, 10,
                new BigDecimal("85.00"),
                new BigDecimal("100.00"));

        venta.setIdVenta(25);

        assertEquals(25, venta.getIdVenta());
    }

    @Test
    void recuperarVentaHistorica() {

        LocalDateTime fecha = LocalDateTime.of(
                2026, 12, 3, 12, 30);

        Venta venta = new Venta(
                1, "FOLIO-PRUEBA",
                2, 3, 15, fecha,
                new BigDecimal("170.00"),
                new BigDecimal("200.00"));

        assertEquals(1, venta.getIdVenta());
        assertEquals("FOLIO-PRUEBA", venta.getFolioTicket());
        assertEquals(2, venta.getIdUsuario());
        assertEquals(3, venta.getIdCaja());
        assertEquals(15, venta.getIdReserva());
        assertEquals(fecha, venta.getFecha());

        assertEquals(new BigDecimal("170.00"),
                venta.getTotal());

        assertEquals(new BigDecimal("170.00"),
                venta.getSubtotal());

        assertEquals(new BigDecimal("200.00"),
                venta.getEfectivoRecibido());

        assertEquals(new BigDecimal("30.00"),
                venta.getCambio());

        assertEquals("EFECTIVO", venta.getMetodoPago());

        assertEquals("COMPLETADA", venta.getEstado());
        }

    @Test
    void calcularCambioConDecimales() {

        Venta venta = new Venta(
                1, 1, 10,
                new BigDecimal("85.75"),
                new BigDecimal("100.00"));

        assertEquals(new BigDecimal("14.25"),
                venta.getCambio());
    }
}