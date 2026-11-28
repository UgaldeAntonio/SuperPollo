package com.superpollo.configuracion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionSQLite {

    private static final String URL_PREDETERMINADA = "jdbc:sqlite:superpollo.db";

    public static Connection conectar() throws SQLException {

            String url = System.getProperty("superpollo.db.url", URL_PREDETERMINADA
    );

Connection conexion = DriverManager.getConnection(url);
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            conexion.close();
            throw e;
        }

        return conexion;
    }
}