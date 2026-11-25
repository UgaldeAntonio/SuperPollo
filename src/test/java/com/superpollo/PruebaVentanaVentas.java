package com.superpollo;

import com.superpollo.vista.VentanaVentas;
import javax.swing.SwingUtilities;

public class PruebaVentanaVentas {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            VentanaVentas ventana = new VentanaVentas();
            ventana.setVisible(true);

        });
    }
}
