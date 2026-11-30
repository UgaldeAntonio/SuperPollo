package com.superpollo;

import com.superpollo.configuracion.ConexionSQLite;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;

public class CargarDatosPrueba {

    public static void main(String[] args) {

        try {

            cargarDatos();

            System.out.println("Datos de prueba cargados");

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void cargarDatos() throws Exception {

        try (InputStream archivo = CargarDatosPrueba.class
                .getResourceAsStream("/datos_prueba.sql")) {

            if (archivo == null) {
                throw new Exception("No se encontro datos_prueba.sql");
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

                } catch (Exception e) {

                    conexion.rollback();
                    throw e;
                }
            }
        }
    }
}