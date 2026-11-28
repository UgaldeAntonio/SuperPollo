package com.superpollo;

import com.superpollo.configuracion.DatosIniciales;
import com.superpollo.configuracion.InicializadorBD;
import com.superpollo.vista.VentanaLogin;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Punto de entrada del sistema SuperPollo.
 *
 * Ejecutar con:  mvn compile exec:java -Dexec.mainClass=com.superpollo.Main
 */
public class Main {

    public static void main(String[] args) {

        try {
            InicializadorBD.inicializar();
            DatosIniciales.sembrar();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                null,
                "No se pudo iniciar la base de datos:\n"
                    + e.getMessage(),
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
