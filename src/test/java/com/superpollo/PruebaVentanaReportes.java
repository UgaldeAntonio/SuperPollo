package com.superpollo;

import com.superpollo.vista.VentanaReportes;
import javax.swing.SwingUtilities;

public class PruebaVentanaReportes {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            VentanaReportes ventana = new VentanaReportes();

            ventana.setVisible(true);
        });
    }
}