package com.superpollo;

import com.superpollo.configuracion.ConexionSQLite;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.math.BigDecimal;

public class PruebaDatos {

    public static void main(String[] args) {

        String sql = "SELECT id_producto, nombre, "
                   + "precio_unitario, stock_actual FROM productos";

        try (Connection conexion = ConexionSQLite.conectar();
             Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {

            while (resultado.next()) {

                BigDecimal precio = BigDecimal.valueOf(
                    resultado.getLong("precio_unitario"), 2
                );

                System.out.println(
                    "ID: " + resultado.getInt("id_producto")
                    + " | Producto: " + resultado.getString("nombre")
                    + " | Precio: $" + precio
                    + " | Stock: " + resultado.getInt("stock_actual")
                );
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
