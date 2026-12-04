package com.superpollo;

import com.superpollo.vista.VentanaVentas;
import javax.swing.SwingUtilities;

public class PruebaTresCajas {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            for (int i = 1; i <= 3; i++) {

                VentanaVentas ventana = new VentanaVentas(
                        i, "Cajero de prueba " + i, i);

                ventana.setLocation(30 * i, 30 * i);

                ventana.setVisible(true);
            }
        });
    }
}