package com.superpollo.repositorio;

import com.superpollo.configuracion.ConexionSQLite;
import com.superpollo.modelo.ResumenVenta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import java.time.LocalDate;

import com.superpollo.modelo.Venta;
import java.time.LocalDateTime;

public class ReporteVentaRepository {

    public List<ResumenVenta> listarVentas() throws SQLException {

        List<ResumenVenta> ventas = new ArrayList<>();

        String sql = """
            SELECT id_venta, folio_ticket, fecha_hora,
                   total, estado
            FROM ventas
            ORDER BY id_venta DESC
            """;

        try (Connection con = ConexionSQLite.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                ResumenVenta venta = new ResumenVenta(
                    rs.getInt("id_venta"),
                    rs.getString("folio_ticket"),
                    rs.getString("fecha_hora"),
                    BigDecimal.valueOf(rs.getLong("total"), 2),
                    rs.getString("estado")
                );

                ventas.add(venta);
            }
        }

        return ventas;
    }

    public List<ResumenVenta> listarVentasPorFecha(
            LocalDate inicio, LocalDate fin) throws SQLException {

        List<ResumenVenta> ventas = new ArrayList<>();

        String sql = """
            SELECT id_venta, folio_ticket, fecha_hora,
                total, estado
            FROM ventas
            WHERE date(fecha_hora) BETWEEN ? AND ?
            ORDER BY id_venta DESC
            """;

        try (Connection con = ConexionSQLite.conectar();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, inicio.toString());
            ps.setString(2, fin.toString());

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    ResumenVenta venta = new ResumenVenta(
                        rs.getInt("id_venta"),
                        rs.getString("folio_ticket"),
                        rs.getString("fecha_hora"),
                        BigDecimal.valueOf(rs.getLong("total"), 2),
                        rs.getString("estado")
                    );

                    ventas.add(venta);
                }
            }
        }

        return ventas;
    }

    public Venta buscarVentaPorId(int idVenta) throws SQLException {

        String sql = "SELECT * FROM ventas WHERE id_venta = ?";

        try (Connection con = ConexionSQLite.conectar();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idVenta);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Venta(
                        rs.getInt("id_venta"),
                        rs.getString("folio_ticket"),
                        rs.getInt("id_usuario"),
                        LocalDateTime.parse(rs.getString("fecha_hora")),
                        BigDecimal.valueOf(rs.getLong("subtotal"), 2),
                        BigDecimal.valueOf(rs.getLong("total"), 2),
                        rs.getString("metodo_pago"),
                        BigDecimal.valueOf(rs.getLong("monto_recibido"), 2),
                        BigDecimal.valueOf(rs.getLong("cambio"), 2),
                        rs.getString("estado")
                    );
                }
            }
        }

        return null;
    }
}