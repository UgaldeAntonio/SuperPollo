package com.superpollo;

import com.superpollo.modelo.DetalleReserva;
import com.superpollo.repositorio.ReservaRepository;
import java.math.BigDecimal;
import java.sql.SQLException;

public class PruebaModificarCantidad {

    public static void main(String[] args) throws SQLException {

        ReservaRepository repositorio =
                new ReservaRepository();

        int reserva1 = repositorio.crearReserva(1, 1);
        int reserva2 = repositorio.crearReserva(2, 2);

        try {

            // Reservar dos combos individuales
            repositorio.reservarCombo(reserva1, 1, 1, 1, 2);

            int idDetalle = repositorio
                    .listarDetalles(reserva1, 1, 1).get(0);

            comprobarCantidad(repositorio, reserva1, 2);

            System.out.println("Cantidad inicial: 2 combos");

            // Aumentar la cantidad
            repositorio.modificarCantidad(
                    reserva1, 1, 1, idDetalle, 3);

            comprobarCantidad(repositorio, reserva1, 3);

            System.out.println("Cantidad aumentada a 3 combos");

            // Intentar superar las existencias
            try {

                repositorio.modificarCantidad(
                        reserva1, 1, 1, idDetalle, 4);

                throw new IllegalStateException(
                        "La modificacion debio ser rechazada");

            } catch (SQLException e) {

                if (!e.getMessage().startsWith(
                        "Existencias insuficientes")) {
                    throw e;
                }

                System.out.println("Aumento rechazado");
                System.out.println(e.getMessage());
            }

            comprobarCantidad(repositorio, reserva1, 3);

            System.out.println("Cantidad anterior conservada");

            // Disminuir la cantidad
            repositorio.modificarCantidad(
                    reserva1, 1, 1, idDetalle, 1);

            comprobarCantidad(repositorio, reserva1, 1);

            System.out.println("Cantidad reducida a 1 combo");

            // Comprobar que se liberaron los refrescos
            repositorio.reservarProducto(reserva2, 2, 2, 4, 2);

            System.out.println("Caja 2: Dos refrescos reservados");

        } finally {

            try {
                repositorio.cancelarReserva(reserva1, 1, 1);
            } finally {
                repositorio.cancelarReserva(reserva2, 2, 2);
            }
        }

        System.out.println("Prueba finalizada correctamente");
    }

    private static void comprobarCantidad(
            ReservaRepository repositorio,
            int idReserva, int cantidadEsperada)
            throws SQLException {

        DetalleReserva detalle = repositorio
                .consultarCarrito(idReserva, 1, 1).get(0);

        if (detalle.getCantidad() != cantidadEsperada) {
            throw new IllegalStateException(
                    "La cantidad es incorrecta");
        }

        BigDecimal subtotalEsperado =
                new BigDecimal("90.00").multiply(
                        BigDecimal.valueOf(cantidadEsperada));

        if (detalle.getSubtotal()
                .compareTo(subtotalEsperado) != 0) {

            throw new IllegalStateException(
                    "El subtotal es incorrecto");
        }

        System.out.println(
                "Subtotal: $" + detalle.getSubtotal());
    }
}