package com.superpollo;

import com.superpollo.configuracion.DatosIniciales;
import com.superpollo.configuracion.InicializadorMariaDB;
import com.superpollo.vista.VentanaLogin;

import javax.swing.SwingUtilities;

public class PruebaVentanaLogin {

    public static void main(String[] args) throws Exception {

        InicializadorMariaDB.inicializar();
        DatosIniciales.sembrar();

        SwingUtilities.invokeLater(() ->
            new VentanaLogin().setVisible(true)
        );
    }
}
