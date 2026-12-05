package com.superpollo.servicio;

import com.superpollo.modelo.Venta;
import com.superpollo.configuracion.ConexionMariaDB;
import com.superpollo.repositorio.ReporteVentaRepository;

import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;

public class TicketService {

    public String generarTicket(Venta venta) throws SQLException {

        if (venta == null || venta.getIdVenta() <= 0) {

            throw new IllegalArgumentException(
                    "La venta no es valida");
        }

        // Recuperar los datos registrados de la venta
        ReporteVentaRepository repositorio =
                new ReporteVentaRepository();

        venta = repositorio.buscarVentaPorId(
                venta.getIdVenta());

        if (venta == null) {

            throw new SQLException("La venta no existe");
        }

        StringBuilder ticket = new StringBuilder();

        DateTimeFormatter formato =
                DateTimeFormatter.ofPattern(
                        "dd/MM/yyyy HH:mm:ss");

        ticket.append("        SUPER POLLOS\n");
        ticket.append("      Tolcayuca, Hidalgo\n");

        ticket.append("             Caja ")
                .append(venta.getIdCaja()).append("\n");

        ticket.append("--------------------------------\n");

        ticket.append("Venta: ")
                .append(venta.getIdVenta()).append("\n");

        ticket.append("Folio: ")
                .append(venta.getFolioTicket()).append("\n");

        ticket.append("Fecha: ")
                .append(venta.getFecha().format(formato))
                .append("\n");

        ticket.append("Cajero ID: ")
                .append(venta.getIdUsuario()).append("\n");

        ticket.append("--------------------------------\n");

        agregarDetalles(ticket, venta.getIdVenta());

        ticket.append("--------------------------------\n");

        ticket.append("Subtotal: $")
                .append(venta.getSubtotal().setScale(2))
                .append("\n");

        ticket.append("Total: $")
                .append(venta.getTotal().setScale(2))
                .append("\n");

        ticket.append("Metodo de pago: ")
                .append(venta.getMetodoPago()).append("\n");

        ticket.append("Efectivo recibido: $")
                .append(venta.getEfectivoRecibido().setScale(2))
                .append("\n");

        ticket.append("Cambio: $")
                .append(venta.getCambio().setScale(2))
                .append("\n");

        ticket.append("--------------------------------\n");
        ticket.append("    Gracias por su compra\n");

        return ticket.toString();
    }

    private void agregarDetalles(StringBuilder ticket, int idVenta)
            throws SQLException {

        String sql = """
                SELECT COALESCE(p.nombre, c.nombre) AS nombre,
                d.cantidad,
                d.precio_unitario,
                d.cantidad * d.precio_unitario AS subtotal
                FROM detalle_ventas d
                LEFT JOIN productos p
                ON d.id_producto = p.id_producto
                LEFT JOIN combos c
                ON d.id_combo = c.id_combo
                WHERE d.id_venta = ?
                ORDER BY d.id_detalle
                """;

        try (Connection con = ConexionMariaDB.conectar();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idVenta);

            try (ResultSet rs = ps.executeQuery()) {

                boolean tieneDetalles = false;

                while (rs.next()) {

                    tieneDetalles = true;

                    String nombre = rs.getString("nombre");

                    int cantidad = rs.getInt("cantidad");

                    BigDecimal precio =
                            rs.getBigDecimal("precio_unitario");

                    BigDecimal subtotal =
                            rs.getBigDecimal("subtotal");

                    ticket.append(nombre).append("\n");

                    ticket.append(cantidad)
                            .append(" x $").append(precio)
                            .append(" = $").append(subtotal)
                            .append("\n");
                }

                if (!tieneDetalles) {

                    throw new SQLException(
                            "La venta no contiene detalles");
                }
            }
        }
    }
}