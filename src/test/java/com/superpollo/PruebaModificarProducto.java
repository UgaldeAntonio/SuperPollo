package com.superpollo;

import com.superpollo.repositorio.ReservaRepository;
import com.superpollo.modelo.DetalleReserva;
import java.math.BigDecimal;
import java.sql.SQLException;

public class PruebaModificarProducto {

    public static void main(String[] args) throws SQLException {

        ReservaRepository repositorio =
                new ReservaRepository();

        int reserva1 = repositorio.crearReserva(1, 1);
        int reserva2 = 0;

        try {

            reserva2 = repositorio.crearReserva(2, 2);

            // Reservar diez papas
            repositorio.reservarProducto(reserva1, 1, 1, 3, 10);

            int idDetalle = repositorio
                    .listarDetalles(reserva1, 1, 1).get(0);

            // Aumentar la cantidad
            repositorio.modificarCantidad(
                    reserva1, 1, 1, idDetalle, 20);

            System.out.println("Cantidad aumentada a 20 papas");

            // Disminuir la cantidad
            repositorio.modificarCantidad(
                    reserva1, 1, 1, idDetalle, 5);

            System.out.println("Cantidad reducida a 5 papas");

            DetalleReserva detalle = repositorio
                    .consultarCarrito(reserva1, 1, 1).get(0);

            if (detalle.getCantidad() != 5) {
                throw new IllegalStateException(
                        "La cantidad es incorrecta");
            }

            if (detalle.getSubtotal()
                    .compareTo(new BigDecimal("150.00")) != 0) {

                throw new IllegalStateException(
                        "El subtotal es incorrecto");
            }

            System.out.println(
                    "Subtotal: $" + detalle.getSubtotal());

            // Reservar las unidades restantes
            repositorio.reservarProducto(reserva2, 2, 2, 3, 25);

            System.out.println("Caja 2: 25 papas reservadas");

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