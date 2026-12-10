package com.superpollo.configuracion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionMariaDB {

    private static final String URL_PREDETERMINADA =
            "jdbc:mariadb://127.0.0.1:3307/superpollo";

    private static final String USUARIO_PREDETERMINADO =
            "superpollo_app";

    public static Connection conectar() throws SQLException {

        String url = obtenerConfiguracion(
                "SUPERPOLLO_DB_URL",
                "superpollo.db.url",
                URL_PREDETERMINADA);

        String usuario = obtenerConfiguracion(
                "SUPERPOLLO_DB_USER",
                "superpollo.db.user",
                USUARIO_PREDETERMINADO);

        String contrasena = obtenerConfiguracion(
                "SUPERPOLLO_DB_PASSWORD",
                "superpollo.db.password",
                null);

        if (contrasena == null || contrasena.isBlank()) {
            throw new SQLException(
                    "Faltan las credenciales de MariaDB");
        }

        return DriverManager.getConnection(
                url, usuario, contrasena);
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

        // Conservar la contraseña sin modificaciones.
        if ("superpollo.db.password".equals(propiedad)) {
            return valor;
        }

        return valor.trim();
    }
}