package com.superpollo.configuracion;

/**
 * Configuracion de la caja asignada a cada computadora.
 */
public final class ConfiguracionCaja {

    private ConfiguracionCaja() {
    }

    public static int idCaja() {

        String valor =
                System.getProperty("superpollo.caja", "1");

        try {

            int id = Integer.parseInt(valor.trim());

            if (id >= 1 && id <= 3) {
                return id;
            }

        } catch (NumberFormatException e) {
            // La configuracion no es numerica.
        }

        throw new IllegalArgumentException(
                "La caja debe ser 1, 2 o 3");
    }
}