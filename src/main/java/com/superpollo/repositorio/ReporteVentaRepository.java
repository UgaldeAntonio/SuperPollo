package com.superpollo.repositorio;

import com.superpollo.configuracion.ConexionMariaDB;
import com.superpollo.modelo.ResumenVenta;
import com.superpollo.modelo.Venta;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReporteVentaRepository {

    public List<ResumenVenta> listarVentas() throws SQLException {

        String sql = """
                SELECT id_venta, folio_ticket, fecha_hora,
                       total, estado, id_caja, id_usuario
                FROM ventas
                ORDER BY id_venta DESC
                """;

        try (Connection con = ConexionMariaDB.conectar();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            return convertirResumenes(rs);
        }
    }

    public List<ResumenVenta> listarVentasPorFecha(
            LocalDate inicio, LocalDate fin) throws SQLException {

        if (inicio == null || fin == null || inicio.isAfter(fin)) {

            throw new IllegalArgumentException(
                    "El rango de fechas no es valido");
        }

        String sql = """
                SELECT id_venta, folio_ticket, fecha_hora,
                       total, estado, id_caja, id_usuario
                FROM ventas
                WHERE fecha_hora >= ?
                    AND fecha_hora < ?
                ORDER BY id_venta DESC
                """;

        try (Connection con = ConexionMariaDB.conectar();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setTimestamp(1,
                    Timestamp.valueOf(inicio.atStartOfDay()));

            ps.setTimestamp(2,
                    Timestamp.valueOf(
                            fin.plusDays(1).atStartOfDay()));

            try (ResultSet rs = ps.executeQuery()) {

                return convertirResumenes(rs);
            }
        }
    }

    private List<ResumenVenta> convertirResumenes(ResultSet rs)
            throws SQLException {

        List<ResumenVenta> ventas = new ArrayList<>();

        while (rs.next()) {

            ResumenVenta venta = new ResumenVenta(
                    rs.getInt("id_venta"),
                    rs.getString("folio_ticket"),
                    rs.getTimestamp("fecha_hora")
                            .toLocalDateTime().toString(),
                    rs.getBigDecimal("total"),
                    rs.getString("estado"),
                    rs.getInt("id_caja"),
                    rs.getInt("id_usuario")
            );

            ventas.add(venta);
        }

        return ventas;
    }

    public Venta buscarVentaPorId(int idVenta)
            throws SQLException {

        String sql = """
                SELECT id_venta, folio_ticket, id_usuario,
                       id_caja, id_reserva, fecha_hora,
                       subtotal, total, metodo_pago,
                       monto_recibido, cambio, estado
                FROM ventas
                WHERE id_venta = ?
                """;

        try (Connection con = ConexionMariaDB.conectar();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idVenta);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Venta(
                            rs.getInt("id_venta"),
                            rs.getString("folio_ticket"),
                            rs.getInt("id_usuario"),
                            rs.getInt("id_caja"),
                            rs.getInt("id_reserva"),
                            rs.getTimestamp("fecha_hora")
                                    .toLocalDateTime(),
                            rs.getBigDecimal("subtotal"),
                            rs.getBigDecimal("total"),
                            rs.getString("metodo_pago"),
                            rs.getBigDecimal("monto_recibido"),
                            rs.getBigDecimal("cambio"),
                            rs.getString("estado")
                    );
                }
            }
        }

        return null;
    }
}