package com.superpollo;

import com.superpollo.repositorio.ReservaRepository;
import java.sql.SQLException;
import java.util.concurrent.*;

public class PruebaConcurrenciaReservas {

    public static void main(String[] args) throws Exception {

        ReservaRepository repositorio =
                new ReservaRepository();

        int[] reservas = new int[3];

        ExecutorService ejecutor =
                Executors.newFixedThreadPool(3);

        CountDownLatch preparados = new CountDownLatch(3);
        CountDownLatch inicio = new CountDownLatch(1);

        try {

            // Crear una reserva para cada caja
            for (int i = 0; i < 3; i++) {

                reservas[i] = repositorio.crearReserva(
                        i + 1, i + 1);
            }

            // Preparar las tres solicitudes
            Future<Boolean> caja1 = ejecutor.submit(() ->
                    intentarReserva(repositorio, reservas[0],
                            1, preparados, inicio));

            Future<Boolean> caja2 = ejecutor.submit(() ->
                    intentarReserva(repositorio, reservas[1],
                            2, preparados, inicio));

            Future<Boolean> caja3 = ejecutor.submit(() ->
                    intentarReserva(repositorio, reservas[2],
                            3, preparados, inicio));

            if (!preparados.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException(
                        "Las cajas no estuvieron listas");
            }

            System.out.println("Iniciando las tres cajas");

            // Liberar simultaneamente las solicitudes
            inicio.countDown();

            int aceptadas = 0;

            if (caja1.get()) {
                aceptadas++;
            }

            if (caja2.get()) {
                aceptadas++;
            }

            if (caja3.get()) {
                aceptadas++;
            }

            int rechazadas = 3 - aceptadas;

            System.out.println("Reservas aceptadas: " + aceptadas);
            System.out.println("Reservas rechazadas: " + rechazadas);

            if (aceptadas != 1 || rechazadas != 2) {
                throw new IllegalStateException(
                        "El control de concurrencia es incorrecto");
            }

            int unidadesReservadas = 0;

            for (int i = 0; i < 3; i++) {

                for (var detalle : repositorio.consultarCarrito(
                        reservas[i], i + 1, i + 1)) {

                    unidadesReservadas += detalle.getCantidad();
                }
            }

            System.out.println(
                    "Refrescos reservados: " + unidadesReservadas);

            if (unidadesReservadas != 2) {
                throw new IllegalStateException(
                        "Las unidades reservadas son incorrectas");
            }

        } finally {

            inicio.countDown();
            ejecutor.shutdownNow();

            if (!ejecutor.awaitTermination(30, TimeUnit.SECONDS)) {
                throw new IllegalStateException(
                        "Las solicitudes no han terminado");
            }

            for (int i = 0; i < 3; i++) {

                if (reservas[i] != 0) {

                    repositorio.cancelarReserva(
                            reservas[i], i + 1, i + 1);
                }
            }
        }

        System.out.println("Reservas canceladas correctamente");
        System.out.println("Prueba finalizada correctamente");
    }

    private static boolean intentarReserva(
            ReservaRepository repositorio,
            int idReserva, int idCaja,
            CountDownLatch preparados,
            CountDownLatch inicio) throws Exception {

        preparados.countDown();
        inicio.await();

        try {

            repositorio.reservarProducto(
                    idReserva, idCaja, idCaja, 4, 2);

            System.out.println(
                    "Caja " + idCaja + ": Reserva aceptada");

            return true;

        } catch (SQLException e) {

            if (!e.getMessage().startsWith(
                    "Existencias insuficientes")) {

                throw e;
            }

            System.out.println(
                    "Caja " + idCaja + ": Reserva rechazada");

            return false;
        }
    }
}