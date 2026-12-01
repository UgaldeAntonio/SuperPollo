package com.superpollo.repositorio;

import com.superpollo.configuracion.ConexionMariaDB;
import java.sql.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeMap;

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

    private int bloquearInventario(Connection conexion, int idProducto)
                throws SQLException {

            String sql = """
                    SELECT stock_actual
                    FROM inventario
                    WHERE id_producto = ?
                    FOR UPDATE
                    """;

            try (PreparedStatement ps = conexion.prepareStatement(sql)) {

                ps.setInt(1, idProducto);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new SQLException(
                                "El producto no tiene un registro de inventario");
                    }

                    return rs.getInt("stock_actual");
                }
            }
        }

        private int consultarDisponibles(Connection conexion, int idProducto)
                throws SQLException {

            int stockActual = bloquearInventario(conexion, idProducto);

            String sql = """
                    SELECT COALESCE(SUM(rp.cantidad), 0) AS reservados
                    FROM reserva_productos rp
                    INNER JOIN detalle_reservas dr
                        ON rp.id_detalle_reserva = dr.id_detalle_reserva
                    INNER JOIN reservas r
                        ON dr.id_reserva = r.id_reserva
                    WHERE rp.id_producto = ?
                        AND r.estado = 'ACTIVA'
                        AND r.fecha_expiracion > NOW()
                    """;

            try (PreparedStatement ps = conexion.prepareStatement(sql)) {

                ps.setInt(1, idProducto);

                try (ResultSet rs = ps.executeQuery()) {

                    rs.next();

                    return stockActual - rs.getInt("reservados");
                }
            }
        }

        private void validarReserva(Connection conexion, int idReserva)
                throws SQLException {

            String sql = """
                    SELECT id_reserva
                    FROM reservas
                    WHERE id_reserva = ?
                        AND estado = 'ACTIVA'
                        AND fecha_expiracion > NOW()
                    FOR UPDATE
                    """;

            try (PreparedStatement ps = conexion.prepareStatement(sql)) {

                ps.setInt(1, idReserva);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new SQLException(
                                "La reserva no existe o ya no esta vigente");
                    }
                }
            }
        }

        public void reservarProducto(int idReserva, int idProducto,
            int cantidad) throws SQLException {

        if (cantidad <= 0) {
            throw new SQLException("La cantidad debe ser mayor a cero");
        }

        try (Connection conexion = ConexionMariaDB.conectar()) {

            conexion.setTransactionIsolation(
                    Connection.TRANSACTION_READ_COMMITTED);

            conexion.setAutoCommit(false);

            try {

                validarReserva(conexion, idReserva);

                int disponibles = consultarDisponibles(
                        conexion, idProducto);

                if (disponibles < cantidad) {
                    throw new SQLException(
                            "Existencias insuficientes. Disponibles: "
                            + disponibles);
                }

                String sqlProducto = """
                        SELECT p.precio_unitario
                        FROM productos p
                        INNER JOIN categorias c
                            ON p.id_categoria = c.id_categoria
                        WHERE p.id_producto = ?
                            AND p.activo = 1
                            AND c.activo = 1
                        """;

                java.math.BigDecimal precio;

                try (PreparedStatement ps =
                        conexion.prepareStatement(sqlProducto)) {

                    ps.setInt(1, idProducto);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "El producto no esta disponible");
                        }

                        precio = rs.getBigDecimal("precio_unitario");
                    }
                }

                String sqlDetalle = """
                        INSERT INTO detalle_reservas
                            (id_reserva, id_producto,
                            cantidad, precio_unitario)
                        VALUES (?, ?, ?, ?)
                        """;

                int idDetalle;

                try (PreparedStatement ps =
                        conexion.prepareStatement(
                            sqlDetalle,
                            Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, idReserva);
                    ps.setInt(2, idProducto);
                    ps.setInt(3, cantidad);
                    ps.setBigDecimal(4, precio);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo registrar el detalle");
                    }

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "No se obtuvo el id del detalle");
                        }

                        idDetalle = rs.getInt(1);
                    }
                }

                String sqlReservaProducto = """
                        INSERT INTO reserva_productos
                            (id_detalle_reserva, id_producto, cantidad)
                        VALUES (?, ?, ?)
                        """;

                try (PreparedStatement ps =
                        conexion.prepareStatement(sqlReservaProducto)) {

                    ps.setInt(1, idDetalle);
                    ps.setInt(2, idProducto);
                    ps.setInt(3, cantidad);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo reservar el producto");
                    }
                }

                validarReserva(conexion, idReserva);

                conexion.commit();

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;
            }
        }
    }

    public void cancelarReserva(int idReserva)
            throws SQLException {

        String sql = """
                UPDATE reservas
                SET estado = 'CANCELADA'
                WHERE id_reserva = ?
                    AND estado = 'ACTIVA'
                    AND fecha_expiracion > NOW()
                """;

        try (Connection conexion = ConexionMariaDB.conectar()) {

            conexion.setAutoCommit(false);

            try {

                validarReserva(conexion, idReserva);

                try (PreparedStatement ps =
                        conexion.prepareStatement(sql)) {

                    ps.setInt(1, idReserva);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo cancelar la reserva");
                    }
                }

                conexion.commit();

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;
            }
        }
    }

    private Map<Integer, Integer> consultarComponentes(
            Connection conexion, int idCombo, int cantidad)
            throws SQLException {

        Map<Integer, Integer> componentes = new TreeMap<>();

        String sql = """
                SELECT id_producto, cantidad
                FROM combo_detalle
                WHERE id_combo = ?
                """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idCombo);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    int idProducto = rs.getInt("id_producto");

                    int unidades = Math.multiplyExact(
                            rs.getInt("cantidad"), cantidad);

                    componentes.put(idProducto, unidades);
                }
            }
        }

        if (componentes.isEmpty()) {
            throw new SQLException("El combo no tiene productos");
        }

        return componentes;
    }

    private BigDecimal consultarPrecioCombo(
            Connection conexion, int idCombo)
            throws SQLException {

        String sql = """
                SELECT precio_combo
                FROM combos
                WHERE id_combo = ?
                    AND activo = 1
                    AND (fecha_inicio IS NULL
                        OR fecha_inicio <= CURRENT_DATE())
                    AND (fecha_fin IS NULL
                        OR fecha_fin >= CURRENT_DATE())
                """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idCombo);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException(
                            "El combo no esta disponible");
                }

                return rs.getBigDecimal("precio_combo");
            }
        }
    }

    public void reservarCombo(int idReserva, int idCombo,
            int cantidad) throws SQLException {

        if (cantidad <= 0) {
            throw new SQLException("La cantidad debe ser mayor a cero");
        }

        try (Connection conexion = ConexionMariaDB.conectar()) {

            conexion.setTransactionIsolation(
                    Connection.TRANSACTION_READ_COMMITTED);

            conexion.setAutoCommit(false);

            try {

                validarReserva(conexion, idReserva);

                BigDecimal precio = consultarPrecioCombo(
                        conexion, idCombo);

                Map<Integer, Integer> componentes =
                        consultarComponentes(
                                conexion, idCombo, cantidad);

                // Comprobar disponibilidad de cada componente
                for (Map.Entry<Integer, Integer> componente
                        : componentes.entrySet()) {

                    int idProducto = componente.getKey();
                    int unidades = componente.getValue();

                    int disponibles = consultarDisponibles(
                            conexion, idProducto);

                    if (disponibles < unidades) {
                        throw new SQLException(
                                "Existencias insuficientes del producto "
                                + idProducto + ". Disponibles: "
                                + disponibles);
                    }

                    String sqlProducto = """
                            SELECT p.id_producto
                            FROM productos p
                            INNER JOIN categorias c
                                ON p.id_categoria = c.id_categoria
                            WHERE p.id_producto = ?
                                AND p.activo = 1
                                AND c.activo = 1
                            """;

                    try (PreparedStatement ps =
                            conexion.prepareStatement(sqlProducto)) {

                        ps.setInt(1, idProducto);

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException(
                                        "Un componente del combo no esta disponible");
                            }
                        }
                    }
                }

                // Registrar el combo en la reserva
                String sqlDetalle = """
                        INSERT INTO detalle_reservas
                            (id_reserva, id_combo,
                            cantidad, precio_unitario)
                        VALUES (?, ?, ?, ?)
                        """;

                int idDetalle;

                try (PreparedStatement ps =
                        conexion.prepareStatement(
                                sqlDetalle,
                                Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, idReserva);
                    ps.setInt(2, idCombo);
                    ps.setInt(3, cantidad);
                    ps.setBigDecimal(4, precio);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo registrar el combo");
                    }

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "No se obtuvo el id del detalle");
                        }

                        idDetalle = rs.getInt(1);
                    }
                }

                // Reservar los componentes del combo
                String sqlComponentes = """
                        INSERT INTO reserva_productos
                            (id_detalle_reserva, id_producto, cantidad)
                        VALUES (?, ?, ?)
                        """;

                try (PreparedStatement ps =
                        conexion.prepareStatement(sqlComponentes)) {

                    for (Map.Entry<Integer, Integer> componente
                            : componentes.entrySet()) {

                        ps.setInt(1, idDetalle);
                        ps.setInt(2, componente.getKey());
                        ps.setInt(3, componente.getValue());

                        if (ps.executeUpdate() != 1) {
                            throw new SQLException(
                                    "No se pudo reservar un componente");
                        }
                    }
                }

                validarReserva(conexion, idReserva);

                conexion.commit();

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;
            }
        }
    }

    public void eliminarDetalle(int idReserva, int idDetalle)
            throws SQLException {

        String sql = """
                DELETE FROM detalle_reservas
                WHERE id_detalle_reserva = ?
                    AND id_reserva = ?
                """;

        try (Connection conexion = ConexionMariaDB.conectar()) {

            conexion.setTransactionIsolation(
                    Connection.TRANSACTION_READ_COMMITTED);

            conexion.setAutoCommit(false);

            try {

                validarReserva(conexion, idReserva);

                try (PreparedStatement ps =
                        conexion.prepareStatement(sql)) {

                    ps.setInt(1, idDetalle);
                    ps.setInt(2, idReserva);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "El detalle no pertenece a la reserva");
                    }
                }

                conexion.commit();

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;
            }
        }
    }

    public java.util.List<Integer> listarDetalles(int idReserva)
            throws SQLException {

        java.util.List<Integer> detalles =
                new java.util.ArrayList<>();

        String sql = """
                SELECT id_detalle_reserva
                FROM detalle_reservas
                WHERE id_reserva = ?
                ORDER BY id_detalle_reserva
                """;

        try (Connection conexion = ConexionMariaDB.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idReserva);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    detalles.add(rs.getInt("id_detalle_reserva"));
                }
            }
        }

        return detalles;
    }

}