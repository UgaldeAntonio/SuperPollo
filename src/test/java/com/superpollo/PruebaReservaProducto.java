package com.superpollo;

import com.superpollo.repositorio.ReservaRepository;
import java.sql.SQLException;

public class PruebaReservaProducto {

    public static void main(String[] args) throws SQLException {

        ReservaRepository repositorio =
                new ReservaRepository();

        // Crear una reserva para cada caja
        int reserva1 = repositorio.crearReserva(1, 1);
        int reserva2 = repositorio.crearReserva(2, 2);

        // Reservar dos refrescos en la caja 1
        repositorio.reservarProducto(reserva1, 4, 2);

        System.out.println("Caja 1: Dos refrescos reservados");
        System.out.println("ID de reserva: " + reserva1);

        // Intentar reservar tres refrescos en la caja 2
        try {

            repositorio.reservarProducto(reserva2, 4, 3);

            throw new IllegalStateException(
                    "La reserva debio ser rechazada");

        } catch (SQLException e) {

            if (!e.getMessage().startsWith("Existencias insuficientes")) {
                throw e;
            }

            System.out.println("Caja 2: Reserva rechazada");
            System.out.println(e.getMessage());
        }

        System.out.println("ID de reserva caja 2: " + reserva2);
        System.out.println("Prueba finalizada correctamente");
    }
}