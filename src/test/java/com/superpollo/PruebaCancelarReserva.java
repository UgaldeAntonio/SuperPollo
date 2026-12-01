package com.superpollo;

import com.superpollo.repositorio.ReservaRepository;
import java.sql.SQLException;

public class PruebaCancelarReserva {

    public static void main(String[] args) throws SQLException {

        ReservaRepository repositorio =
                new ReservaRepository();

        repositorio.cancelarReserva(1);

        System.out.println("Reserva 1 cancelada correctamente");

        repositorio.cancelarReserva(2);

        System.out.println("Reserva 2 cancelada correctamente");
    }
}