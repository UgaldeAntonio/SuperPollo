package com.superpollo;

import com.superpollo.configuracion.InicializadorMariaDB;
import java.sql.SQLException;

public class PruebaInicializadorMariaDB {

    public static void main(String[] args) {

        try {
            InicializadorMariaDB.inicializar();

            System.out.println("Base de datos verificada correctamente");
            System.out.println("Las 14 tablas existen y utilizan InnoDB");

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error al verificar la base de datos", e);
        }
    }
}