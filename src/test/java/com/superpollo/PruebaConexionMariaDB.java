package com.superpollo;

import com.superpollo.configuracion.ConexionMariaDB;
import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexionMariaDB {

    public static void main(String[] args) {

        try (Connection conexion = ConexionMariaDB.conectar()) {

            System.out.println("Conexion correcta con MariaDB");
            System.out.println("Servidor: "
                    + conexion.getMetaData().getDatabaseProductName());
            System.out.println("Base de datos: "
                    + conexion.getCatalog());

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error de conexion con MariaDB", e);
        }
    }
}