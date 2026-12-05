package com.superpollo.configuracion;

/**
 * Caja que usa esta computadora (el negocio tiene 3 cajas).
 *
 * Se elige al iniciar el programa con la propiedad superpollo.caja:
 *   java -Dsuperpollo.caja=2 ...      (Caja 2)
 * Si no se indica, se usa la Caja 1.
 */
public final class ConfiguracionCaja {

    private ConfiguracionCaja() {
    }

    public static int idCaja() {

        String valor = System.getProperty("superpollo.caja", "1");

        try {
            int id = Integer.parseInt(valor.trim());
            return id > 0 ? id : 1;

        } catch (NumberFormatException e) {
            return 1;
        }
    }
}
