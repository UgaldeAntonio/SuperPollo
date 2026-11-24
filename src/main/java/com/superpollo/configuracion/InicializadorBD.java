package com.superpollo.configuracion;

import java.io.InputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

public class InicializadorBD {

    public static void inicializar() throws IOException, SQLException {

        try (InputStream archivo = InicializadorBD.class
                .getResourceAsStream("/schema.sql")) {

            if (archivo == null) {
                throw new IOException("No se encontro schema.sql");
            }

            String sql = new String(
                archivo.readAllBytes(),
                StandardCharsets.UTF_8
            );

            try (Connection conexion = ConexionSQLite.conectar();
                 Statement sentencia = conexion.createStatement()) {

                conexion.setAutoCommit(false);

                try {
                    for (String instruccion : sql.split(";")) {

                        if (!instruccion.isBlank()) {
                            sentencia.execute(instruccion);
                        }
                    }

                    conexion.commit();

                } catch (SQLException e) {

                    conexion.rollback();
                    throw e;
                }
            }
        }
    }
}
