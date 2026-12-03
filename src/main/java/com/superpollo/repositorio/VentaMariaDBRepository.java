package com.superpollo.repositorio;

import com.superpollo.configuracion.ConexionMariaDB;
import com.superpollo.modelo.Venta;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.util.Map;
import java.util.TreeMap;

public class VentaMariaDBRepository {

    public Venta confirmarVenta(int idReserva, int idCaja,
            int idUsuario, BigDecimal efectivoRecibido)
            throws SQLException {

        if (efectivoRecibido == null
                || efectivoRecibido.signum() <= 0) {

            throw new IllegalArgumentException(
                    "El efectivo recibido no es valido");
        }

        efectivoRecibido = efectivoRecibido.setScale(
                2, RoundingMode.UNNECESSARY);

        try (Connection conexion = ConexionMariaDB.conectar()) {

            conexion.setTransactionIsolation(
                    Connection.TRANSACTION_READ_COMMITTED);

            conexion.setAutoCommit(false);

            try {

                validarReserva(conexion, idReserva,
                        idCaja, idUsuario);

                BigDecimal total =
                        calcularTotal(conexion, idReserva);

                if (efectivoRecibido.compareTo(total) < 0) {

                    throw new SQLException("Efectivo insuficiente");
                }

                Map<Integer, Integer> productos =
                        consultarProductosReservados(
                                conexion, idReserva);

                // Bloquear y comprobar el inventario
                for (Map.Entry<Integer, Integer> producto
                        : productos.entrySet()) {

                    bloquearInventario(conexion,
                            producto.getKey(),
                            producto.getValue());
                }

                validarReserva(conexion, idReserva,
                        idCaja, idUsuario);

                Venta venta = new Venta(
                        idUsuario, idCaja, idReserva,
                        total, efectivoRecibido);

                int idVenta = insertarVenta(conexion, venta);

                venta.setIdVenta(idVenta);

                insertarDetalles(conexion, idVenta, idReserva);

                // Descontar las existencias fisicas
                for (Map.Entry<Integer, Integer> producto
                        : productos.entrySet()) {

                    descontarInventario(conexion,
                            producto.getKey(),
                            producto.getValue());

                    registrarMovimiento(conexion, venta,
                            producto.getKey(),
                            producto.getValue());
                }

                completarReserva(conexion, idReserva);

                conexion.commit();

                return venta;

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;
            }
        }
    }

    private void validarReserva(Connection conexion,
            int idReserva, int idCaja, int idUsuario)
            throws SQLException {

        String sql = """
                SELECT id_reserva
                FROM reservas
                WHERE id_reserva = ?
                    AND id_caja = ?
                    AND id_usuario = ?
                    AND estado = 'ACTIVA'
                    AND fecha_expiracion > NOW()
                FOR UPDATE
                """;

        try (PreparedStatement ps =
                conexion.prepareStatement(sql)) {

            ps.setInt(1, idReserva);
            ps.setInt(2, idCaja);
            ps.setInt(3, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {

                    throw new SQLException(
                            "La reserva no pertenece al cajero o no esta vigente");
                }
            }
        }
    }

    private BigDecimal calcularTotal(Connection conexion,
            int idReserva) throws SQLException {

        String sql = """
                SELECT COALESCE(
                    SUM(cantidad * precio_unitario), 0
                ) AS total
                FROM detalle_reservas
                WHERE id_reserva = ?
                """;

        try (PreparedStatement ps =
                conexion.prepareStatement(sql)) {

            ps.setInt(1, idReserva);

            try (ResultSet rs = ps.executeQuery()) {

                rs.next();

                BigDecimal total = rs.getBigDecimal("total");

                if (total.signum() <= 0) {

                    throw new SQLException("El carrito esta vacio");
                }

                return total;
            }
        }
    }

    private Map<Integer, Integer> consultarProductosReservados(
            Connection conexion, int idReserva)
            throws SQLException {

        Map<Integer, Integer> productos = new TreeMap<>();

        String sql = """
                SELECT rp.id_producto,
                       SUM(rp.cantidad) AS cantidad
                FROM reserva_productos rp
                INNER JOIN detalle_reservas dr
                    ON rp.id_detalle_reserva =
                       dr.id_detalle_reserva
                WHERE dr.id_reserva = ?
                GROUP BY rp.id_producto
                ORDER BY rp.id_producto
                """;

        try (PreparedStatement ps =
                conexion.prepareStatement(sql)) {

            ps.setInt(1, idReserva);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    productos.put(
                            rs.getInt("id_producto"),
                            rs.getInt("cantidad"));
                }
            }
        }

        if (productos.isEmpty()) {

            throw new SQLException(
                    "No existen productos reservados");
        }

        return productos;
    }

    private void bloquearInventario(Connection conexion,
            int idProducto, int cantidad)
            throws SQLException {

        String sql = """
                SELECT stock_actual
                FROM inventario
                WHERE id_producto = ?
                FOR UPDATE
                """;

        try (PreparedStatement ps =
                conexion.prepareStatement(sql)) {

            ps.setInt(1, idProducto);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()
                        || rs.getInt("stock_actual") < cantidad) {

                    throw new SQLException(
                            "Existencias insuficientes del producto "
                            + idProducto);
                }
            }
        }
    }

    private int insertarVenta(Connection conexion, Venta venta)
            throws SQLException {

        String sql = """
                INSERT INTO ventas (
                    folio_ticket, id_usuario, id_caja,
                    id_reserva, fecha_hora, subtotal,
                    total, monto_recibido, cambio,
                    metodo_pago, estado
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps =
                conexion.prepareStatement(sql,
                        Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, venta.getFolioTicket());
            ps.setInt(2, venta.getIdUsuario());
            ps.setInt(3, venta.getIdCaja());
            ps.setInt(4, venta.getIdReserva());

            ps.setTimestamp(5,
                    Timestamp.valueOf(venta.getFecha()));

            ps.setBigDecimal(6, venta.getSubtotal());
            ps.setBigDecimal(7, venta.getTotal());
            ps.setBigDecimal(8, venta.getEfectivoRecibido());
            ps.setBigDecimal(9, venta.getCambio());
            ps.setString(10, venta.getMetodoPago());
            ps.setString(11, venta.getEstado());

            if (ps.executeUpdate() != 1) {

                throw new SQLException(
                        "No se pudo registrar la venta");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (!rs.next()) {

                    throw new SQLException(
                            "No se obtuvo el id de la venta");
                }

                return rs.getInt(1);
            }
        }
    }

    private void insertarDetalles(Connection conexion,
            int idVenta, int idReserva)
            throws SQLException {

        String sql = """
                INSERT INTO detalle_ventas (
                    id_venta, id_producto, id_combo,
                    cantidad, precio_unitario, subtotal
                )
                SELECT ?, id_producto, id_combo,
                       cantidad, precio_unitario,
                       cantidad * precio_unitario
                FROM detalle_reservas
                WHERE id_reserva = ?
                """;

        try (PreparedStatement ps =
                conexion.prepareStatement(sql)) {

            ps.setInt(1, idVenta);
            ps.setInt(2, idReserva);

            if (ps.executeUpdate() <= 0) {

                throw new SQLException(
                        "No se registraron los detalles de venta");
            }
        }
    }

    private void descontarInventario(Connection conexion,
            int idProducto, int cantidad)
            throws SQLException {

        String sql = """
                UPDATE inventario
                SET stock_actual = stock_actual - ?
                WHERE id_producto = ?
                    AND stock_actual >= ?
                """;

        try (PreparedStatement ps =
                conexion.prepareStatement(sql)) {

            ps.setInt(1, cantidad);
            ps.setInt(2, idProducto);
            ps.setInt(3, cantidad);

            if (ps.executeUpdate() != 1) {

                throw new SQLException(
                        "No se pudo descontar el inventario");
            }
        }
    }

    private void registrarMovimiento(Connection conexion,
            Venta venta, int idProducto, int cantidad)
            throws SQLException {

        String sql = """
                INSERT INTO movimientos_inventario (
                    id_producto, id_usuario, id_venta,
                    tipo_movimiento, cantidad,
                    fecha_hora, observaciones
                )
                VALUES (?, ?, ?, 'SALIDA', ?, ?, ?)
                """;

        try (PreparedStatement ps =
                conexion.prepareStatement(sql)) {

            ps.setInt(1, idProducto);
            ps.setInt(2, venta.getIdUsuario());
            ps.setInt(3, venta.getIdVenta());
            ps.setInt(4, cantidad);

            ps.setTimestamp(5,
                    Timestamp.valueOf(venta.getFecha()));

            ps.setString(6,
                    "Venta: " + venta.getFolioTicket());

            if (ps.executeUpdate() != 1) {

                throw new SQLException(
                        "No se pudo registrar el movimiento");
            }
        }
    }

    private void completarReserva(Connection conexion,
            int idReserva) throws SQLException {

        String sql = """
                UPDATE reservas
                SET estado = 'COMPLETADA'
                WHERE id_reserva = ?
                    AND estado = 'ACTIVA'
                    AND fecha_expiracion > NOW()
                """;

        try (PreparedStatement ps =
                conexion.prepareStatement(sql)) {

            ps.setInt(1, idReserva);

            if (ps.executeUpdate() != 1) {

                throw new SQLException(
                        "No se pudo completar la reserva");
            }
        }
    }
}