package com.superpollo.configuracion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD{

    private static final String URL_PREDETERMINADA =
            "jdbc:mariadb://127.0.0.1:3307/superpollo";

    private static final String USUARIO_PREDETERMINADO =
            "superpollo_app";

    private ConexionBD() {
        // Evita crear objetos de esta clase.
    }

    public static Connection conectar() throws SQLException {

        String url = obtenerConfiguracion(
                "SUPERPOLLO_DB_URL",
                "superpollo.db.url",
                URL_PREDETERMINADA
        );

        String usuario = obtenerConfiguracion(
                "SUPERPOLLO_DB_USER",
                "superpollo.db.user",
                USUARIO_PREDETERMINADO
        );

        String password = obtenerConfiguracion(
                "SUPERPOLLO_DB_PASSWORD",
                "superpollo.db.password",
                null
        );

        if (password == null || password.isBlank()) {
            throw new SQLException(
                    "No se configuró la contraseña de MariaDB. "
                    + "Define SUPERPOLLO_DB_PASSWORD."
            );
        }

        return DriverManager.getConnection(
                url,
                usuario,
                password
        );
    }


        private static String obtenerConfiguracion(
                String variableEntorno,
                String propiedad,
                String valorPredeterminado) {

                String valor = System.getProperty(propiedad);

                 if (valor == null || valor.isBlank()) {
                        valor = System.getenv(variableEntorno);
                }

                if (valor == null || valor.isBlank()) {
                        return valorPredeterminado;
                }

                // Conservar la contraseña exactamente como se ingresó.
                if ("superpollo.db.password".equals(propiedad)) {
                        return valor;
                }

                return valor.trim();
        }

}
