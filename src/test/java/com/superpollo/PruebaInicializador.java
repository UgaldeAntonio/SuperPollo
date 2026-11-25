package com.superpollo;

import com.superpollo.configuracion.ConexionSQLite;
import com.superpollo.configuracion.InicializadorBD;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;

public class PruebaInicializador {

    public static void main(String[] args) {

        try {
            InicializadorBD.inicializar();

            System.out.println("Base de datos inicializada");
            System.out.println("Tablas disponibles:");

            try (Connection conexion = ConexionSQLite.conectar();
                 Statement sentencia = conexion.createStatement();
                 ResultSet resultado = sentencia.executeQuery(
                     "SELECT name FROM sqlite_master "
                     + "WHERE type = 'table' "
                     + "AND name NOT LIKE 'sqlite_%' "
                     + "ORDER BY name")) {

                while (resultado.next()) {
                    System.out.println(resultado.getString("name"));
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
