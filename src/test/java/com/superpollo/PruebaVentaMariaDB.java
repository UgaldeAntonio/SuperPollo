package com.superpollo;

import com.superpollo.modelo.Venta;
import com.superpollo.repositorio.ReservaRepository;
import com.superpollo.servicio.VentaService;
import java.math.BigDecimal;
import java.sql.SQLException;

public class PruebaVentaMariaDB {

    public static void main(String[] args) throws SQLException {

        ReservaRepository reservas =
                new ReservaRepository();

        VentaService ventas = new VentaService();

        int idReserva = reservas.crearReserva(1, 1);

        // Agregar articulos al carrito
        reservas.reservarCombo(idReserva, 1, 1, 2, 1);
        reservas.reservarCombo(idReserva, 1, 1, 1, 1);
        reservas.reservarProducto(idReserva, 1, 1, 2, 2);
        reservas.reservarProducto(idReserva, 1, 1, 3, 1);

        System.out.println("Carrito preparado");

        // Comprobar efectivo insuficiente
        try {

            ventas.confirmarVenta(
                    idReserva, 1, 1,
                    new BigDecimal("400.00"));

            throw new IllegalStateException(
                    "El pago debio ser rechazado");

        } catch (SQLException e) {

            if (!"Efectivo insuficiente".equals(e.getMessage())) {
                throw e;
            }

            System.out.println("Pago insuficiente rechazado");
        }

        // Comprobar que el carrito se conserva
        if (reservas.consultarCarrito(idReserva, 1, 1)
                .size() != 4) {

            throw new IllegalStateException(
                    "El carrito no se conservo");
        }

        System.out.println("Carrito conservado correctamente");

        // Confirmar la venta
        Venta venta = ventas.confirmarVenta(
                idReserva, 1, 1,
                new BigDecimal("500.00"));

        if (venta.getIdVenta() <= 0
                || venta.getTotal().compareTo(
                        new BigDecimal("420.00")) != 0
                || venta.getCambio().compareTo(
                        new BigDecimal("80.00")) != 0) {

            throw new IllegalStateException(
                    "Los datos de la venta son incorrectos");
        }

        System.out.println();
        System.out.println("Venta registrada correctamente");
        System.out.println("ID: " + venta.getIdVenta());
        System.out.println("Folio: " + venta.getFolioTicket());
        System.out.println("Caja: " + venta.getIdCaja());
        System.out.println("Reserva: " + venta.getIdReserva());
        System.out.println("Total: $" + venta.getTotal());
        System.out.println("Efectivo: $" + venta.getEfectivoRecibido());
        System.out.println("Cambio: $" + venta.getCambio());
        System.out.println("Estado: " + venta.getEstado());

        // Comprobar que no se pueda cobrar dos veces
        try {

            ventas.confirmarVenta(
                    idReserva, 1, 1,
                    new BigDecimal("500.00"));

            throw new IllegalStateException(
                    "Se permitio un cobro duplicado");

        } catch (SQLException e) {

            if (!"La reserva no pertenece al cajero o no esta vigente"
                    .equals(e.getMessage())) {

                throw e;
            }

            System.out.println("Cobro duplicado rechazado");
        }

        if (!reservas.consultarCarrito(idReserva, 1, 1)
                .isEmpty()) {

            throw new IllegalStateException(
                    "La reserva sigue vigente");
        }

        System.out.println("Prueba finalizada correctamente");
    }
}