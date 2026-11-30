package com.superpollo.repositorio;

import com.superpollo.configuracion.ConexionMariaDB;
import java.sql.*;

public class ReservaRepository {

    public int crearReserva(int idCaja, int idUsuario)
            throws SQLException {

        String sqlCaja = """
                SELECT id_caja
                FROM cajas
                WHERE id_caja = ? AND activo = 1
                FOR UPDATE
                """;

        String sqlActiva = """
                SELECT id_reserva
                FROM reservas
                WHERE id_caja = ?
                    AND estado = 'ACTIVA'
                    AND fecha_expiracion > NOW()
                """;
        
        String sqlUsuario = """
                SELECT u.id_usuario
                FROM usuarios u
                INNER JOIN roles r
                    ON u.id_rol = r.id_rol
                WHERE u.id_usuario = ?
                    AND u.activo = 1
                    AND r.nombre_rol = 'CAJERO'
                """;

        String sqlReserva = """
                INSERT INTO reservas
                    (id_caja, id_usuario, fecha_expiracion)
                VALUES (?, ?, DATE_ADD(NOW(), INTERVAL 10 MINUTE))
                """;

        try (Connection conexion = ConexionMariaDB.conectar()) {

            conexion.setAutoCommit(false);

            try {

                // Verificar y bloquear la caja
                try (PreparedStatement ps =
                        conexion.prepareStatement(sqlCaja)) {

                    ps.setInt(1, idCaja);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "La caja no existe o esta inactiva");
                        }
                    }
                }

                // Verificar si existe una reserva activa
                try (PreparedStatement ps =
                        conexion.prepareStatement(sqlActiva)) {

                    ps.setInt(1, idCaja);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            throw new SQLException(
                                    "La caja ya tiene una reserva activa");
                        }
                    }
                }

                // Verificar el usuario
                try (PreparedStatement ps =
                        conexion.prepareStatement(sqlUsuario)) {

                    ps.setInt(1, idUsuario);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "El usuario no es un cajero activo");
                        }
                    }
                }

                // Crear la reserva
                try (PreparedStatement ps =
                        conexion.prepareStatement(
                            sqlReserva,
                            Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, idCaja);
                    ps.setInt(2, idUsuario);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo crear la reserva");
                    }

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (rs.next()) {

                            int idReserva = rs.getInt(1);

                            conexion.commit();

                            return idReserva;
                        }

                        throw new SQLException(
                                "No se obtuvo el id de la reserva");
                    }
                }

            } catch (SQLException e) {

                conexion.rollback();
                throw e;
            }
        }
    }
}