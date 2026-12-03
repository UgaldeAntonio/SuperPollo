package com.superpollo;

import com.superpollo.modelo.Venta;
import com.superpollo.repositorio.ReservaRepository;
import com.superpollo.servicio.VentaService;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.concurrent.*;

public class PruebaConcurrenciaVentas {

    public static void main(String[] args) throws Exception {

        ReservaRepository reservas = new ReservaRepository();
        VentaService ventas = new VentaService();

        int reserva1 = reservas.crearReserva(1, 1);
        int reserva2 = reservas.crearReserva(2, 2);

        reservas.reservarProducto(reserva1, 1, 1, 3, 1);
        reservas.reservarProducto(reserva2, 2, 2, 3, 1);

        ExecutorService ejecutor =
                Executors.newFixedThreadPool(3);

        CountDownLatch preparados = new CountDownLatch(3);
        CountDownLatch inicio = new CountDownLatch(1);

        try {

            Future<Boolean> cobro1 = ejecutor.submit(() ->
                    cobrar(ventas, reserva1, 1,
                            preparados, inicio));

            Future<Boolean> cobro2 = ejecutor.submit(() ->
                    cobrar(ventas, reserva2, 2,
                            preparados, inicio));

            // Intentar cobrar nuevamente la reserva 1
            Future<Boolean> cobroDuplicado = ejecutor.submit(() ->
                    cobrar(ventas, reserva1, 1,
                            preparados, inicio));

            if (!preparados.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException(
                        "Las cajas no estuvieron listas");
            }

            inicio.countDown();

            int aceptados = 0;

            if (cobro1.get(60, TimeUnit.SECONDS)) {
                aceptados++;
            }

            if (cobro2.get(60, TimeUnit.SECONDS)) {
                aceptados++;
            }

            if (cobroDuplicado.get(60, TimeUnit.SECONDS)) {
                aceptados++;
            }

            int rechazados = 3 - aceptados;

            System.out.println("Cobros aceptados: " + aceptados);
            System.out.println("Cobros rechazados: " + rechazados);

            if (aceptados != 2 || rechazados != 1) {

                throw new IllegalStateException(
                        "El control de concurrencia es incorrecto");
            }

            if (!reservas.consultarCarrito(reserva1, 1, 1).isEmpty()
                    || !reservas.consultarCarrito(reserva2, 2, 2).isEmpty()) {

                throw new IllegalStateException(
                        "Las reservas siguen vigentes");
            }

        } finally {

            inicio.countDown();
            ejecutor.shutdownNow();
        }

        System.out.println("Prueba finalizada correctamente");
    }

    private static boolean cobrar(
            VentaService ventas, int idReserva, int idCaja,
            CountDownLatch preparados, CountDownLatch inicio)
            throws Exception {

        preparados.countDown();
        inicio.await();

        try {

            Venta venta = ventas.confirmarVenta(
                    idReserva, idCaja, idCaja,
                    new BigDecimal("50.00"));

            if (venta.getTotal().compareTo(
                    new BigDecimal("30.00")) != 0
                    || venta.getCambio().compareTo(
                    new BigDecimal("20.00")) != 0) {

                throw new IllegalStateException(
                        "El importe de la venta es incorrecto");
            }

            System.out.println(
                    "Caja " + idCaja + ": Cobro aceptado");

            return true;

        } catch (SQLException e) {

            if (!"La reserva no pertenece al cajero o no esta vigente"
                    .equals(e.getMessage())) {

                throw e;
            }

            System.out.println(
                    "Caja " + idCaja + ": Cobro rechazado");

            return false;
        }
    }
}
