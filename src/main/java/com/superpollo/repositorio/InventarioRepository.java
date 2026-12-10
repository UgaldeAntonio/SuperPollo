
package com.superpollo.repositorio;

import com.superpollo.configuracion.ConexionBD;
import com.superpollo.modelo.Inventario;
import com.superpollo.modelo.MovimientoInventario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InventarioRepository {

    public Optional<Inventario> buscarPorProducto(int idProducto)
            throws SQLException {

        String sql = """
                SELECT id_producto, stock_actual,
                       stock_minimo, fecha_actualizacion
                FROM inventario
                WHERE id_producto = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idProducto);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapearInventario(rs));
                }
            }
        }

        return Optional.empty();
    }

    public List<Inventario> listarTodos() throws SQLException {

        String sql = """
                SELECT id_producto, stock_actual,
                       stock_minimo, fecha_actualizacion
                FROM inventario
                ORDER BY id_producto
                """;

        List<Inventario> inventarios = new ArrayList<>();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                inventarios.add(mapearInventario(rs));
            }
        }

        return inventarios;
    }

    public List<Inventario> listarBajoMinimo()
            throws SQLException {

        String sql = """
                SELECT id_producto, stock_actual,
                       stock_minimo, fecha_actualizacion
                FROM inventario
                WHERE stock_actual <= stock_minimo
                ORDER BY stock_actual
                """;

        List<Inventario> inventarios = new ArrayList<>();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                inventarios.add(mapearInventario(rs));
            }
        }

        return inventarios;
    }

    public boolean actualizarStockMinimo(
            int idProducto, int nuevoMinimo)
            throws SQLException {

        if (idProducto <= 0 || nuevoMinimo < 0) {
            throw new IllegalArgumentException(
                    "Identificador o stock mínimo inválido."
            );
        }

        String sql = """
                UPDATE inventario
                SET stock_minimo = ?
                WHERE id_producto = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, nuevoMinimo);
            ps.setInt(2, idProducto);

            return ps.executeUpdate() == 1;
        }
    }

    public void registrarEntrada(
            int idProducto,
            int cantidad,
            int idUsuario,
            String observaciones) throws SQLException {

        registrarMovimiento(
                idProducto,
                cantidad,
                idUsuario,
                "ENTRADA",
                observaciones
        );
    }

    public void registrarSalida(
            int idProducto,
            int cantidad,
            int idUsuario,
            String observaciones) throws SQLException {

        registrarMovimiento(
                idProducto,
                cantidad,
                idUsuario,
                "SALIDA",
                observaciones
        );
    }

    private void registrarMovimiento(
        int idProducto,
        int cantidad,
        int idUsuario,
        String tipo,
        String observaciones) throws SQLException {

    if (idProducto <= 0 || idUsuario <= 0 || cantidad <= 0) {
        throw new IllegalArgumentException(
                "Los datos del movimiento no son válidos."
        );
    }

    if (!"ENTRADA".equals(tipo) && !"SALIDA".equals(tipo)) {
        throw new IllegalArgumentException(
                "Tipo de movimiento no válido."
        );
    }

    String consulta = """
            SELECT stock_actual
            FROM inventario
            WHERE id_producto = ?
            FOR UPDATE
            """;

    String consultaReservas = """
            SELECT COALESCE(SUM(rp.cantidad), 0)
                   AS total_reservado
            FROM reserva_productos rp
            INNER JOIN detalle_reservas dr
                ON rp.id_detalle_reserva = dr.id_detalle_reserva
            INNER JOIN reservas r
                ON dr.id_reserva = r.id_reserva
            WHERE rp.id_producto = ?
              AND r.estado = 'ACTIVA'
              AND r.fecha_expiracion > CURRENT_TIMESTAMP
            """;

    String actualizar = """
            UPDATE inventario
            SET stock_actual = ?
            WHERE id_producto = ?
            """;

    String insertar = """
            INSERT INTO movimientos_inventario
            (id_producto, id_usuario, id_venta,
             tipo_movimiento, cantidad, observaciones)
            VALUES (?, ?, NULL, ?, ?, ?)
            """;

    try (Connection conexion = ConexionBD.conectar()) {

        conexion.setTransactionIsolation(
                Connection.TRANSACTION_READ_COMMITTED
        );

        conexion.setAutoCommit(false);

        try {

            int stockActual;

            // 1. Consultar y bloquear el inventario.
            try (PreparedStatement ps =
                         conexion.prepareStatement(consulta)) {

                ps.setInt(1, idProducto);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new SQLException(
                                "El producto no tiene un "
                                + "registro de inventario."
                        );
                    }

                    stockActual = rs.getInt("stock_actual");
                }
            }

            int nuevoStock;

            // 2. Calcular las nuevas existencias.
            if ("ENTRADA".equals(tipo)) {

                nuevoStock = Math.addExact(
                        stockActual, cantidad
                );

            } else {

                long stockReservado = 0;

                // Consultar las reservas vigentes.
                try (PreparedStatement ps =
                             conexion.prepareStatement(
                                     consultaReservas)) {

                    ps.setInt(1, idProducto);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            stockReservado =
                                    rs.getLong("total_reservado");
                        }
                    }
                }

                long stockDisponible = Math.max(
                        0L, stockActual - stockReservado
                );

                // Impedir salidas que afecten reservas.
                if (cantidad > stockDisponible) {

                    throw new IllegalArgumentException(
                            "Existencias disponibles insuficientes."
                            + "\nStock físico: " + stockActual
                            + "\nStock reservado: " + stockReservado
                            + "\nStock disponible: " + stockDisponible
                    );
                }

                nuevoStock = stockActual - cantidad;
            }

            // 3. Actualizar las existencias.
            try (PreparedStatement ps =
                         conexion.prepareStatement(actualizar)) {

                ps.setInt(1, nuevoStock);
                ps.setInt(2, idProducto);

                if (ps.executeUpdate() != 1) {
                    throw new SQLException(
                            "No se pudo actualizar el inventario."
                    );
                }
            }

            // 4. Registrar el movimiento.
            try (PreparedStatement ps =
                         conexion.prepareStatement(insertar)) {

                ps.setInt(1, idProducto);
                ps.setInt(2, idUsuario);
                ps.setString(3, tipo);
                ps.setInt(4, cantidad);
                ps.setString(5, observaciones);

                if (ps.executeUpdate() != 1) {
                    throw new SQLException(
                            "No se pudo registrar el movimiento."
                    );
                }
            }

            // 5. Confirmar las operaciones.
            conexion.commit();

        } catch (SQLException | RuntimeException e) {

            try {
                conexion.rollback();
            } catch (SQLException errorRollback) {
                e.addSuppressed(errorRollback);
            }

            throw e;
        }

    } catch (ArithmeticException e) {

        throw new SQLException(
                "El cálculo del inventario excede "
                + "el límite permitido.",
                e
        );
    }
}

    public List<MovimientoInventario> listarMovimientos(
            int idProducto) throws SQLException {

        String sql = """
                SELECT id_movimiento, id_producto, id_usuario,
                       tipo_movimiento, cantidad, fecha_hora,
                       observaciones
                FROM movimientos_inventario
                WHERE id_producto = ?
                ORDER BY fecha_hora DESC, id_movimiento DESC
                """;

        List<MovimientoInventario> movimientos = new ArrayList<>();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idProducto);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    MovimientoInventario movimiento =
                            new MovimientoInventario();

                    movimiento.setIdMovimiento(
                            rs.getInt("id_movimiento"));

                    movimiento.setIdProducto(
                            rs.getInt("id_producto"));

                    movimiento.setIdUsuario(
                            rs.getInt("id_usuario"));

                    movimiento.setTipoMovimiento(
                            rs.getString("tipo_movimiento"));

                    movimiento.setCantidad(
                            rs.getInt("cantidad"));

                    if (rs.getTimestamp("fecha_hora") != null) {
                        movimiento.setFechaHora(
                                rs.getTimestamp("fecha_hora")
                                        .toLocalDateTime());
                    }

                    movimiento.setObservaciones(
                            rs.getString("observaciones"));

                    movimientos.add(movimiento);
                }
            }
        }

        return movimientos;
    }

    private Inventario mapearInventario(ResultSet rs)
            throws SQLException {

        return new Inventario(
                rs.getInt("id_producto"),
                rs.getInt("stock_actual"),
                rs.getInt("stock_minimo"),
                rs.getTimestamp("fecha_actualizacion")
                        .toLocalDateTime()
        );
    }
}
