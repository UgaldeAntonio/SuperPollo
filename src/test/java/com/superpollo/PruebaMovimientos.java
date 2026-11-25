package com.superpollo;

import com.superpollo.configuracion.ConexionSQLite;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PruebaMovimientos {

    public static void main(String[] args) {

        String sql = """
            SELECT p.nombre, m.tipo_movimiento,
                   m.cantidad, m.stock_anterior,
                   m.stock_nuevo
            FROM movimientos_inventario m
            INNER JOIN productos p
                ON m.id_producto = p.id_producto
            ORDER BY m.id_producto
            """;

        try (Connection conexion = ConexionSQLite.conectar();
             Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {

            while (resultado.next()) {

                System.out.println(
                    "Producto: " + resultado.getString("nombre")
                    + " | Tipo: " + resultado.getString("tipo_movimiento")
                    + " | Cantidad: " + resultado.getInt("cantidad")
                    + " | Antes: " + resultado.getInt("stock_anterior")
                    + " | Despues: " + resultado.getInt("stock_nuevo")
                );
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}