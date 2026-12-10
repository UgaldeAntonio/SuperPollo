package com.superpollo.configuracion;

import java.sql.Connection;
import java.sql.SQLException;

public final class ConexionBD {

    private ConexionBD() {
        // Evita crear objetos de esta clase.
    }

    public static Connection conectar() throws SQLException {
        return ConexionMariaDB.conectar();
    }
}