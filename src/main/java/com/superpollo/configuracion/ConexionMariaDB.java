package com.superpollo.configuracion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionMariaDB {

    private static final String URL_PREDETERMINADA =
            "jdbc:mariadb://127.0.0.1:3307/superpollo";

    public static Connection conectar() throws SQLException {

        String url = System.getProperty(
                "superpollo.db.url", URL_PREDETERMINADA);

        String usuario = System.getenv("SUPERPOLLO_DB_USER");
        String contrasena = System.getenv("SUPERPOLLO_DB_PASSWORD");

        if (usuario == null || usuario.isBlank()
                || contrasena == null || contrasena.isBlank()) {
            throw new SQLException(
                    "Faltan las credenciales de MariaDB");
        }

        return DriverManager.getConnection(
                url, usuario, contrasena);
    }
}