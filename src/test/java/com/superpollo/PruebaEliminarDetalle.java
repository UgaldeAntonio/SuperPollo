package com.superpollo;

import com.superpollo.repositorio.ReservaRepository;
import java.sql.SQLException;
import java.util.List;

public class PruebaEliminarDetalle {

    public static void main(String[] args) throws SQLException {

        ReservaRepository repositorio =
                new ReservaRepository();

        int reserva1 = repositorio.crearReserva(1, 1);
        int reserva2 = repositorio.crearReserva(2, 2);

        try {

            // Agregar articulos al carrito
            repositorio.reservarCombo(reserva1, 1, 1, 1, 2);
            repositorio.reservarProducto(reserva1, 1, 1, 2, 1);

            System.out.println("Caja 1: Dos combos y un helado");

            List<Integer> detalles =
                    repositorio.listarDetalles(reserva1, 1, 1);

            if (detalles.size() != 2) {
                throw new IllegalStateException(
                        "Se esperaban dos detalles");
            }

            // Eliminar los combos
            repositorio.eliminarDetalle(
                    reserva1, 1, 1, detalles.get(0));

            System.out.println("Caja 1: Combos eliminados");

            // Comprobar que el helado se conserva
            if (!repositorio.listarDetalles(reserva1, 1, 1)
                    .equals(List.of(detalles.get(1)))) {

                throw new IllegalStateException(
                        "El helado debio permanecer reservado");
            }

            System.out.println("Caja 1: Helado conservado");

            // Comprobar que los refrescos fueron liberados
            repositorio.reservarProducto(reserva2, 2, 2, 4, 3);

            System.out.println("Caja 2: Tres refrescos reservados");

            // Comprobar que los pollos fueron liberados
            repositorio.reservarProducto(reserva2, 2, 2, 1, 50);

            System.out.println("Caja 2: 50 pollos reservados");

        } finally {

            try {
                repositorio.cancelarReserva(reserva1, 1, 1);
            } finally {
                repositorio.cancelarReserva(reserva2, 2, 2);
            }
        }

        System.out.println("Prueba finalizada correctamente");
    }
}