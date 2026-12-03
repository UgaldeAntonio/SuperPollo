package com.superpollo;

import com.superpollo.repositorio.ReservaRepository;
import java.sql.SQLException;

public class PruebaReservaProducto {

    public static void main(String[] args) throws SQLException {

        ReservaRepository repositorio =
                new ReservaRepository();

        int reserva1 = repositorio.crearReserva(1, 1);
        int reserva2 = 0;

        try {

            reserva2 = repositorio.crearReserva(2, 2);

            repositorio.reservarProducto(reserva1, 1, 1, 4, 2);

            System.out.println("Caja 1: Dos refrescos reservados");

            try {

                repositorio.reservarProducto(reserva2, 2, 2, 4, 3);

                throw new IllegalStateException(
                        "La reserva debio ser rechazada");

            } catch (SQLException e) {

                if (!e.getMessage().startsWith(
                        "Existencias insuficientes")) {
                    throw e;
                }

                System.out.println("Caja 2: Reserva rechazada");
                System.out.println(e.getMessage());
            }

        } finally {

            try {
                repositorio.cancelarReserva(reserva1, 1, 1);
            } finally {
                if (reserva2 != 0) {
                    repositorio.cancelarReserva(reserva2, 2, 2);
                }
            }
        }

        System.out.println("Prueba finalizada correctamente");
    }
}