package com.superpollo;

import com.superpollo.repositorio.ReservaRepository;
import java.sql.SQLException;

public class PruebaPropietarioReserva {

    public static void main(String[] args) throws SQLException {

        ReservaRepository repositorio =
                new ReservaRepository();

        int idReserva = repositorio.crearReserva(1, 1);

        try {

            repositorio.reservarProducto(idReserva, 1, 1, 4, 2);

            int idDetalle = repositorio
                    .listarDetalles(idReserva, 1, 1).get(0);

            // Intentar consultar un carrito ajeno
            if (!repositorio.consultarCarrito(idReserva, 2, 2)
                    .isEmpty()) {

                throw new IllegalStateException(
                        "Se permitio consultar una reserva ajena");
            }

            System.out.println("Consulta ajena rechazada");

            if (!repositorio.listarDetalles(idReserva, 2, 2)
                    .isEmpty()) {

                throw new IllegalStateException(
                        "Se permitio consultar detalles ajenos");
            }

            System.out.println("Consulta de detalles ajenos rechazada");

            // Intentar modificar una reserva ajena
            comprobarRechazo("Agregar producto", () ->
                    repositorio.reservarProducto(
                            idReserva, 2, 2, 2, 1));

            comprobarRechazo("Agregar combo", () ->
                    repositorio.reservarCombo(
                            idReserva, 2, 2, 1, 1));

            comprobarRechazo("Modificar cantidad", () ->
                    repositorio.modificarCantidad(
                            idReserva, 2, 2, idDetalle, 1));

            comprobarRechazo("Eliminar detalle", () ->
                    repositorio.eliminarDetalle(
                            idReserva, 2, 2, idDetalle));

            comprobarRechazo("Cancelar reserva", () ->
                    repositorio.cancelarReserva(
                            idReserva, 2, 2));

            comprobarRechazo("Renovar reserva", () ->
                    repositorio.renovarReserva(
                            idReserva, 2, 2));

            // Comprobar los identificadores por separado
            comprobarRechazo("Cajero incorrecto", () ->
                    repositorio.cancelarReserva(
                            idReserva, 1, 2));

            comprobarRechazo("Caja incorrecta", () ->
                    repositorio.cancelarReserva(
                            idReserva, 2, 1));

            // Comprobar que el carrito original se conserva
            var carrito = repositorio
                    .consultarCarrito(idReserva, 1, 1);

            if (carrito.size() != 1
                    || carrito.get(0).getCantidad() != 2
                    || carrito.get(0).getIdDetalle() != idDetalle) {

                throw new IllegalStateException(
                        "El carrito original fue modificado");
            }

            System.out.println("Carrito original conservado");

        } finally {

            repositorio.cancelarReserva(idReserva, 1, 1);
        }

        System.out.println("Prueba finalizada correctamente");
    }

    private static void comprobarRechazo(
            String operacion, Operacion prueba)
            throws SQLException {

        try {

            prueba.ejecutar();

            throw new IllegalStateException(
                    "Se permitio la operacion: " + operacion);

        } catch (SQLException e) {

            if (!e.getMessage().equals(
                    "La reserva no pertenece al cajero o no esta vigente")
                    && !e.getMessage().equals(
                    "No se pudo renovar la reserva")) {

                throw e;
            }

            System.out.println(operacion + ": Rechazado");
        }
    }

    @FunctionalInterface
    private interface Operacion {

        void ejecutar() throws SQLException;
    }
}