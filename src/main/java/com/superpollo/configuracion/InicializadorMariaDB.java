package com.superpollo.configuracion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class InicializadorMariaDB {

    public static void inicializar() throws SQLException {

        String[] tablas = {
            "roles",
            "usuarios",
            "cajas",
            "categorias",
            "productos",
            "inventario",
            "combos",
            "combo_detalle",
            "reservas",
            "detalle_reservas",
            "reserva_productos",
            "ventas",
            "detalle_ventas",
            "movimientos_inventario"
        };

        String sql = """
                SELECT COUNT(*)
                FROM information_schema.TABLES
                WHERE TABLE_SCHEMA = DATABASE()
                AND TABLE_NAME = ?
                AND TABLE_TYPE = 'BASE TABLE'
                AND ENGINE = 'InnoDB'
                """;

        try (Connection conexion = ConexionMariaDB.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            for (String tabla : tablas) {

                sentencia.setString(1, tabla);

                try (ResultSet resultado = sentencia.executeQuery()) {

                    if (!resultado.next() || resultado.getInt(1) == 0) {
                        throw new SQLException(
                                "Tabla faltante o incompatible: " + tabla);
                    }
                }
            }
        }
    }
}