package com.superpollo;

import com.superpollo.configuracion.ConexionSQLite;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PruebaRegistrosVenta {

    public static void main(String[] args) {

        String[] tablas = {
            "ventas",
            "detalle_ventas",
            "movimientos_inventario"
        };

        try (Connection conexion = ConexionSQLite.conectar();
             Statement sentencia = conexion.createStatement()) {

            for (String tabla : tablas) {

                String sql = "SELECT COUNT(*) AS total FROM " + tabla;

                try (ResultSet resultado = sentencia.executeQuery(sql)) {

                    if (resultado.next()) {
                        System.out.println(
                            tabla + ": " + resultado.getInt("total")
                        );
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}