package com.superpollo;

import com.superpollo.modelo.Venta;
import com.superpollo.modelo.ResumenVenta;
import com.superpollo.repositorio.ReporteVentaRepository;
import com.superpollo.servicio.TicketService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.sql.SQLException;
import java.util.List;

public class PruebaTicketsReportesMariaDB {

    public static void main(String[] args) throws SQLException {

        ReporteVentaRepository reportes =
                new ReporteVentaRepository();

        TicketService tickets = new TicketService();

        List<ResumenVenta> ventas = reportes.listarVentas();

        BigDecimal total = BigDecimal.ZERO;

        System.out.println("Reporte general de ventas");

        for (ResumenVenta resumen : ventas) {

            System.out.println(
                    "Venta: " + resumen.getIdVenta()
                    + " | Caja: " + resumen.getIdCaja()
                    + " | Cajero: " + resumen.getIdUsuario()
                    + " | Total: $" + resumen.getTotal());

            total = total.add(resumen.getTotal());
        }

        System.out.println("Cantidad de ventas: " + ventas.size());
        System.out.println("Total vendido: $" + total);

        if (ventas.size() != 3
                || total.compareTo(new BigDecimal("480.00")) != 0) {

            throw new IllegalStateException(
                    "El reporte general es incorrecto");
        }

        // Recuperar la primera venta
        Venta venta = reportes.buscarVentaPorId(1);

        if (venta == null
                || venta.getIdCaja() != 1
                || venta.getIdReserva() <= 0
                || venta.getTotal().compareTo(
                        new BigDecimal("420.00")) != 0) {

            throw new IllegalStateException(
                    "Los datos de la venta son incorrectos");
        }

        // Comprobar el filtro por fecha
        LocalDate fecha = venta.getFecha().toLocalDate();

        List<ResumenVenta> ventasFecha =
                reportes.listarVentasPorFecha(fecha, fecha);

        if (ventasFecha.size() != 3) {

            throw new IllegalStateException(
                    "El filtro por fecha es incorrecto");
        }

        System.out.println("Filtro por fecha correcto");

        // Comprobar el ticket de la primera venta
        String ticket = tickets.generarTicket(venta);

        if (!ticket.contains("Caja 1")
                || !ticket.contains("Combo familiar")
                || !ticket.contains("Combo individual")
                || !ticket.contains("Total: $420.00")
                || !ticket.contains("Cambio: $80.00")) {

            throw new IllegalStateException(
                    "El contenido del ticket es incorrecto");
        }

        System.out.println();
        System.out.println(ticket);

        // Comprobar el ticket de la segunda caja
        ResumenVenta resumenCaja2 = ventas.stream()
                .filter(v -> v.getIdCaja() == 2)
                .findFirst()
                .orElseThrow();

        Venta ventaCaja2 = reportes.buscarVentaPorId(
                resumenCaja2.getIdVenta());

        String ticketCaja2 =
                tickets.generarTicket(ventaCaja2);

        if (!ticketCaja2.contains("Caja 2")
                || !ticketCaja2.contains("Total: $30.00")
                || !ticketCaja2.contains("Cambio: $20.00")) {

            throw new IllegalStateException(
                    "El ticket de la caja 2 es incorrecto");
        }

        System.out.println("Ticket de caja 2 correcto");
        System.out.println("Prueba finalizada correctamente");
    }
}
