package com.superpollo;

import com.superpollo.repositorio.ReservaRepository;
import java.sql.SQLException;

public class PruebaReservaCombo {

    public static void main(String[] args) throws SQLException {

        ReservaRepository repositorio =
                new ReservaRepository();

        // Crear una reserva para cada caja
        int reserva1 = repositorio.crearReserva(1, 1);
        int reserva2 = repositorio.crearReserva(2, 2);
        int reserva3 = repositorio.crearReserva(3, 3);

        // Reservar dos combos individuales
        repositorio.reservarCombo(reserva1, 1, 1, 1, 2);

        System.out.println("Caja 1: Dos combos reservados");

        // Intentar reservar dos refrescos
        try {

            repositorio.reservarProducto(reserva2, 2, 2, 4, 2);

            throw new IllegalStateException(
                    "La reserva debio ser rechazada");

        } catch (SQLException e) {

            if (!e.getMessage().startsWith("Existencias insuficientes")) {
                throw e;
            }

            System.out.println("Caja 2: Reserva rechazada");
            System.out.println(e.getMessage());
        }

        // Reservar el ultimo refresco disponible
        repositorio.reservarProducto(reserva3, 3, 3, 4, 1);

        System.out.println("Caja 3: Un refresco reservado");

        // Cancelar las reservas de prueba
        repositorio.cancelarReserva(reserva1, 1, 1);
        repositorio.cancelarReserva(reserva2, 2, 2);
        repositorio.cancelarReserva(reserva3, 3, 3);

        System.out.println("Reservas canceladas correctamente");
        System.out.println("Prueba finalizada correctamente");
    }
}