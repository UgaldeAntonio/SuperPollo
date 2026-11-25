package com.superpollo;

import com.superpollo.configuracion.ConexionSQLite;
import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args) {

        try (Connection conexion = ConexionSQLite.conectar()) {

            System.out.println("Conexion exitosa a SQLite");

        } catch (SQLException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}
