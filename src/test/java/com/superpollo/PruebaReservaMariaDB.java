package com.superpollo;

import com.superpollo.repositorio.ReservaRepository;
import java.sql.SQLException;

public class PruebaReservaMariaDB {

    public static void main(String[] args) throws SQLException {

        ReservaRepository repositorio =
                new ReservaRepository();

        int idReserva = repositorio.crearReserva(3, 999);

        System.out.println("Reserva creada correctamente");
        System.out.println("ID de reserva: " + idReserva);
        System.out.println("Caja: 1");
        System.out.println("Cajero: 1");
    }
}