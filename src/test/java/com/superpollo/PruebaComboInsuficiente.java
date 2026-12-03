package com.superpollo;

import com.superpollo.repositorio.ReservaRepository;
import java.sql.SQLException;

public class PruebaComboInsuficiente {

    public static void main(String[] args) throws SQLException {

        ReservaRepository repositorio =
                new ReservaRepository();

        int reserva1 = repositorio.crearReserva(1, 1);
        int reserva2 = repositorio.crearReserva(2, 2);

        try {

            // Reservar los tres refrescos disponibles
            repositorio.reservarProducto(reserva1, 1, 1, 4, 3);

            System.out.println("Caja 1: Tres refrescos reservados");

            // Intentar reservar un combo individual
            try {

                repositorio.reservarCombo(reserva2, 2, 2, 1, 1);

                throw new IllegalStateException(
                        "El combo debio ser rechazado");

            } catch (SQLException e) {

                if (!e.getMessage().startsWith(
                        "Existencias insuficientes")) {
                    throw e;
                }

                System.out.println("Caja 2: Combo rechazado");
                System.out.println(e.getMessage());
            }

            // Comprobar que no se apartaron pollos
            repositorio.reservarProducto(reserva2, 2, 2, 1, 50);

            System.out.println("Caja 2: 50 pollos reservados");
            System.out.println("Prueba finalizada correctamente");

        } finally {

            try {
                repositorio.cancelarReserva(reserva1, 1, 1);
            } finally {
                repositorio.cancelarReserva(reserva2, 2, 2);
            }
        }
    }
}