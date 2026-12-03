package com.superpollo;

import com.superpollo.configuracion.ConexionMariaDB;
import com.superpollo.repositorio.ReservaRepository;
import java.sql.*;

public class PruebaExpirarReserva {

    public static void main(String[] args) throws Exception {

        ReservaRepository repositorio =
                new ReservaRepository();

        int reserva1 = repositorio.crearReserva(1, 1);

        // Reservar todos los refrescos
        repositorio.reservarProducto(reserva1, 1, 1, 4, 3);

        System.out.println("Caja 1: Tres refrescos reservados");

        // Reducir la vigencia para realizar la prueba
        reducirVigencia(reserva1);

        Thread.sleep(4000);

        int expiradas = repositorio.expirarReservas();

        System.out.println("Reservas expiradas: " + expiradas);

        if (!consultarEstado(reserva1).equals("EXPIRADA")) {
            throw new IllegalStateException(
                    "La reserva debio expirar");
        }

        // Intentar renovar la reserva expirada
        try {

            repositorio.renovarReserva(reserva1, 1, 1);

            throw new IllegalStateException(
                    "La renovacion debio ser rechazada");

        } catch (SQLException e) {

            if (!e.getMessage().equals(
                    "No se pudo renovar la reserva")) {
                throw e;
            }

            System.out.println("Renovacion rechazada correctamente");
        }

        // Comprobar que los refrescos fueron liberados
        int reserva2 = repositorio.crearReserva(2, 2);

        try {

            repositorio.reservarProducto(reserva2, 2, 2, 4, 3);

            System.out.println("Caja 2: Tres refrescos reservados");

        } finally {

            repositorio.cancelarReserva(reserva2, 2, 2);
        }

        System.out.println("Prueba finalizada correctamente");
    }

    private static void reducirVigencia(int idReserva)
            throws SQLException {

        String sql = """
                UPDATE reservas
                SET fecha_expiracion =
                    DATE_ADD(NOW(), INTERVAL 2 SECOND)
                WHERE id_reserva = ?
                """;

        try (Connection conexion = ConexionMariaDB.conectar();
                PreparedStatement ps =
                        conexion.prepareStatement(sql)) {

            ps.setInt(1, idReserva);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "No se pudo reducir la vigencia");
            }
        }
    }

    private static String consultarEstado(int idReserva)
            throws SQLException {

        String sql = """
                SELECT estado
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

                return rs.getString("estado");
            }
        }
    }
}