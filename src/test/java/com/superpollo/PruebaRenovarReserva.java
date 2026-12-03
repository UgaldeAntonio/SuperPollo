package com.superpollo;

import com.superpollo.configuracion.ConexionMariaDB;
import com.superpollo.repositorio.ReservaRepository;
import java.sql.*;
import java.time.LocalDateTime;

public class PruebaRenovarReserva {

    public static void main(String[] args) throws Exception {

        ReservaRepository repositorio =
                new ReservaRepository();

        int idReserva = repositorio.crearReserva(1, 1);

        try {

            repositorio.reservarProducto(idReserva, 1, 1, 4, 2);

            LocalDateTime expiracionOriginal =
                    consultarExpiracion(idReserva);

            System.out.println(
                    "Expiracion original: " + expiracionOriginal);

            // Esperar tres segundos
            Thread.sleep(3000);

            repositorio.renovarReserva(idReserva, 1, 1);

            LocalDateTime nuevaExpiracion =
                    consultarExpiracion(idReserva);

            System.out.println(
                    "Nueva expiracion: " + nuevaExpiracion);

            if (!nuevaExpiracion.isAfter(expiracionOriginal)) {
                throw new IllegalStateException(
                        "La reserva no fue renovada");
            }

            if (repositorio.consultarCarrito(idReserva, 1, 1)
                    .get(0).getCantidad() != 2) {

                throw new IllegalStateException(
                        "Los productos reservados no se conservaron");
            }

            System.out.println("Reserva renovada correctamente");
            System.out.println("Productos reservados conservados");

        } finally {

            repositorio.cancelarReserva(idReserva, 1, 1);
        }

        System.out.println("Prueba finalizada correctamente");
    }

    private static LocalDateTime consultarExpiracion(
            int idReserva) throws SQLException {

        String sql = """
                SELECT fecha_expiracion
                FROM reservas
                WHERE id_reserva = ?
                """;

        try (Connection conexion = ConexionMariaDB.conectar();
                PreparedStatement ps =
                        conexion.prepareStatement(sql)) {

            ps.setInt(1, idReserva);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException(
                            "La reserva no existe");
                }

                return rs.getTimestamp("fecha_expiracion")
                        .toLocalDateTime();
            }
        }
    }
}