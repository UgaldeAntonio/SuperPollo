package com.superpollo;

import com.superpollo.modelo.DetalleReserva;
import com.superpollo.repositorio.ReservaRepository;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class PruebaConsultarCarrito {

    public static void main(String[] args) throws SQLException {

        ReservaRepository repositorio =
                new ReservaRepository();

        int idReserva = repositorio.crearReserva(1, 1);

        try {

            // Agregar articulos al carrito
            repositorio.reservarCombo(idReserva, 1, 1, 1, 2);
            repositorio.reservarProducto(idReserva, 1, 1, 2, 1);

            List<DetalleReserva> carrito =
                    repositorio.consultarCarrito(idReserva, 1, 1);

            if (carrito.size() != 2) {
                throw new IllegalStateException(
                        "Se esperaban dos detalles");
            }

            BigDecimal total = BigDecimal.ZERO;

            System.out.println("Contenido del carrito");

            for (DetalleReserva detalle : carrito) {

                System.out.println(
                        "Articulo: " + detalle.getNombre());

                System.out.println(
                        "Cantidad: " + detalle.getCantidad());

                System.out.println(
                        "Precio: $" + detalle.getPrecioUnitario());

                System.out.println(
                        "Subtotal: $" + detalle.getSubtotal());

                System.out.println();

                total = total.add(detalle.getSubtotal());
            }

            System.out.println("Total: $" + total);

            if (total.compareTo(new BigDecimal("205.00")) != 0) {
                throw new IllegalStateException(
                        "El total de la compra es incorrecto");
            }

        } finally {

            repositorio.cancelarReserva(idReserva, 1, 1);
        }

        System.out.println("Prueba finalizada correctamente");
    }
}