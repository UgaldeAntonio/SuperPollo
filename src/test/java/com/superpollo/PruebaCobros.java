package com.superpollo;

import com.superpollo.configuracion.ConexionSQLite;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.math.BigDecimal;

public class PruebaCobros {

    public static void main(String[] args) throws Exception {

        String sql = "SELECT * FROM ventas ORDER BY id_venta";

        try (Connection con = ConexionSQLite.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                System.out.println(
                    "Venta: " + rs.getInt("id_venta")
                    + " | Total: $" + BigDecimal.valueOf(
                        rs.getLong("total"), 2)
                    + " | Efectivo: $" + BigDecimal.valueOf(
                        rs.getLong("monto_recibido"), 2)
                    + " | Cambio: $" + BigDecimal.valueOf(
                        rs.getLong("cambio"), 2)
                    + " | Estado: " + rs.getString("estado")
                );
            }
        }
    }
}