package com.superpollo;

import com.superpollo.repositorio.ReservaRepository;
import java.sql.SQLException;

public class PruebaCancelarReserva {

    public static void main(String[] args) throws SQLException {

        ReservaRepository repositorio =
                new ReservaRepository();

        int reserva1 = repositorio.crearReserva(1, 1);

        try {

            repositorio.reservarProducto(reserva1, 1, 1, 4, 3);

            System.out.println("Caja 1: Tres refrescos reservados");

        } finally {

            repositorio.cancelarReserva(reserva1, 1, 1);
        }

        System.out.println("Reserva 1 cancelada correctamente");

        int reserva2 = repositorio.crearReserva(2, 2);

        try {

            repositorio.reservarProducto(reserva2, 2, 2, 4, 3);

            System.out.println("Caja 2: Tres refrescos recuperados");

        } finally {

            repositorio.cancelarReserva(reserva2, 2, 2);
        }

        System.out.println("Reserva 2 cancelada correctamente");
        System.out.println("Prueba finalizada correctamente");
    }
}