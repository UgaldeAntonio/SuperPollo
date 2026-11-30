package com.superpollo;

import com.superpollo.configuracion.ConexionSQLite;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;

public class PruebaDetallesVenta {

    public static void main(String[] args) {

        String sql = """
            SELECT
                d.id_venta,
                COALESCE(p.nombre, c.nombre) AS nombre,
                d.cantidad,
                d.precio_unitario,
                d.subtotal
            FROM detalle_ventas d
            LEFT JOIN productos p
                ON d.id_producto = p.id_producto
            LEFT JOIN combos c
                ON d.id_combo = c.id_combo
            ORDER BY d.id_detalle
            """;

        try (Connection conexion = ConexionSQLite.conectar();
             Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {

            while (resultado.next()) {

                System.out.println(
                    "Venta: " + resultado.getInt("id_venta")
                    + " | Nombre: " + resultado.getString("nombre")
                    + " | Cantidad: " + resultado.getInt("cantidad")
                    + " | Precio: $" + BigDecimal.valueOf(
                        resultado.getLong("precio_unitario"), 2)
                    + " | Subtotal: $" + BigDecimal.valueOf(
                        resultado.getLong("subtotal"), 2)
                );
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
