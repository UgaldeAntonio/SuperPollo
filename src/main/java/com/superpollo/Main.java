package com.superpollo;

import com.superpollo.configuracion.DatosIniciales;
import com.superpollo.configuracion.InicializadorMariaDB;
import com.superpollo.vista.VentanaLogin;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import com.superpollo.configuracion.ConfiguracionCaja;
/**
 * Punto de entrada del sistema SuperPollo.
 *
 * Antes de ejecutar:
 *  1) MariaDB encendida y con las tablas creadas (schema_mariadb.sql)
 *  2) Variables de entorno SUPERPOLLO_DB_USER y SUPERPOLLO_DB_PASSWORD
 *  3) (opcional) -Dsuperpollo.caja=2 para usar la Caja 2
 */
public class Main {

    public static void main(String[] args) {

        try {
            ConfiguracionCaja.idCaja();
            InicializadorMariaDB.inicializar();
            DatosIniciales.sembrar();
        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                null,
                "No se pudo conectar con la base de datos MariaDB:\n"
                    + e.getMessage()
                    + "\n\nRevisa que MariaDB esté encendida, que las "
                    + "tablas existan y que las variables\n"
                    + "SUPERPOLLO_DB_USER y SUPERPOLLO_DB_PASSWORD "
                    + "estén configuradas.",
                "SuperPollo",
                JOptionPane.ERROR_MESSAGE
            );

            System.exit(1);
        }

        SwingUtilities.invokeLater(() ->
            new VentanaLogin().setVisible(true)
        );
    }
}
