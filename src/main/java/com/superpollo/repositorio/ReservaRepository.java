package com.superpollo.repositorio;

import com.superpollo.configuracion.ConexionMariaDB;
import java.sql.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeMap;

import com.superpollo.modelo.DetalleReserva;
import java.util.List;
import java.util.ArrayList;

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

    public void reservarProducto(int idReserva, int idCaja,
        int idUsuario, int idProducto, int cantidad) 
        throws SQLException {

        if (cantidad <= 0) {
            throw new SQLException("La cantidad debe ser mayor a cero");
        }

        try (Connection conexion = ConexionMariaDB.conectar()) {

            conexion.setTransactionIsolation(
                    Connection.TRANSACTION_READ_COMMITTED);

            conexion.setAutoCommit(false);

            try {

                validarPropietario(conexion, idReserva, idCaja, idUsuario);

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

    public void cancelarReserva(int idReserva, int idCaja,
        int idUsuario) throws SQLException {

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

                validarPropietario(conexion, idReserva, idCaja, idUsuario);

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

    public void reservarCombo(int idReserva, int idCaja,
        int idUsuario, int idCombo, int cantidad)
        throws SQLException {

        if (cantidad <= 0) {
            throw new SQLException("La cantidad debe ser mayor a cero");
        }

        try (Connection conexion = ConexionMariaDB.conectar()) {

            conexion.setTransactionIsolation(
                    Connection.TRANSACTION_READ_COMMITTED);

            conexion.setAutoCommit(false);

            try {

                validarPropietario(conexion, idReserva, idCaja, idUsuario);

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

    public void eliminarDetalle(int idReserva, int idCaja,
        int idUsuario, int idDetalle) throws SQLException {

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

                validarPropietario(conexion, idReserva, idCaja, idUsuario);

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

    public List<Integer> listarDetalles(int idReserva,
            int idCaja, int idUsuario) throws SQLException {

        List<Integer> detalles = new ArrayList<>();

        String sql = """
                SELECT dr.id_detalle_reserva
                FROM detalle_reservas dr
                INNER JOIN reservas r
                    ON dr.id_reserva = r.id_reserva
                WHERE dr.id_reserva = ?
                    AND r.id_caja = ?
                    AND r.id_usuario = ?
                    AND r.estado = 'ACTIVA'
                    AND r.fecha_expiracion > NOW()
                ORDER BY dr.id_detalle_reserva
                """;

        try (Connection conexion = ConexionMariaDB.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idReserva);
            ps.setInt(2, idCaja);
            ps.setInt(3, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    detalles.add(rs.getInt("id_detalle_reserva"));
                }
            }
        }

        return detalles;
    }

    public List<DetalleReserva> consultarCarrito(
        int idReserva, int idCaja, int idUsuario)
        throws SQLException {

        List<DetalleReserva> carrito = new ArrayList<>();

        String sql = """
                SELECT dr.id_detalle_reserva,
                    COALESCE(dr.id_producto, dr.id_combo) AS id_articulo,
                    COALESCE(p.nombre, c.nombre) AS nombre,
                    CASE
                        WHEN dr.id_combo IS NOT NULL THEN 1
                        ELSE 0
                    END AS combo,
                    dr.cantidad,
                    dr.precio_unitario
                FROM detalle_reservas dr
                INNER JOIN reservas r
                    ON dr.id_reserva = r.id_reserva
                LEFT JOIN productos p
                    ON dr.id_producto = p.id_producto
                LEFT JOIN combos c
                    ON dr.id_combo = c.id_combo
                WHERE dr.id_reserva = ?
                    AND r.id_caja = ?
                    AND r.id_usuario = ?
                    AND r.estado = 'ACTIVA'
                    AND r.fecha_expiracion > NOW()
                ORDER BY dr.id_detalle_reserva
                """;

        try (Connection conexion = ConexionMariaDB.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idReserva);
            ps.setInt(2, idCaja);
            ps.setInt(3, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    DetalleReserva detalle = new DetalleReserva(
                            rs.getInt("id_detalle_reserva"),
                            rs.getInt("id_articulo"),
                            rs.getString("nombre"),
                            rs.getBoolean("combo"),
                            rs.getInt("cantidad"),
                            rs.getBigDecimal("precio_unitario")
                    );

                    carrito.add(detalle);
                }
            }
        }

        return carrito;
    }

    private Map<Integer, Integer> consultarProductosReservados(
            Connection conexion, int idDetalle)
            throws SQLException {

        Map<Integer, Integer> productos = new TreeMap<>();

        String sql = """
                SELECT id_producto, cantidad
                FROM reserva_productos
                WHERE id_detalle_reserva = ?
                ORDER BY id_producto
                """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idDetalle);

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
                    "El detalle no tiene productos reservados");
        }

        return productos;
    }

    public void modificarCantidad(int idReserva, int idCaja,
        int idUsuario, int idDetalle, int nuevaCantidad)
        throws SQLException {

        if (nuevaCantidad <= 0) {
            throw new SQLException("La cantidad debe ser mayor a cero");
        }

        try (Connection conexion = ConexionMariaDB.conectar()) {

            conexion.setTransactionIsolation(
                    Connection.TRANSACTION_READ_COMMITTED);

            conexion.setAutoCommit(false);

            try {

                validarPropietario(conexion, idReserva, idCaja, idUsuario);

                String sqlDetalle = """
                        SELECT cantidad
                        FROM detalle_reservas
                        WHERE id_detalle_reserva = ?
                            AND id_reserva = ?
                        FOR UPDATE
                        """;

                int cantidadActual;

                try (PreparedStatement ps =
                        conexion.prepareStatement(sqlDetalle)) {

                    ps.setInt(1, idDetalle);
                    ps.setInt(2, idReserva);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "El detalle no pertenece a la reserva");
                        }

                        cantidadActual = rs.getInt("cantidad");
                    }
                }

                if (cantidadActual == nuevaCantidad) {
                    conexion.commit();
                    return;
                }

                Map<Integer, Integer> productos =
                        consultarProductosReservados(
                                conexion, idDetalle);

                Map<Integer, Integer> nuevasUnidades =
                        new TreeMap<>();

                // Calcular y validar las nuevas cantidades
                for (Map.Entry<Integer, Integer> producto
                        : productos.entrySet()) {

                    int idProducto = producto.getKey();
                    int unidadesActuales = producto.getValue();

                    if (unidadesActuales % cantidadActual != 0) {
                        throw new SQLException(
                                "Las cantidades reservadas son inconsistentes");
                    }

                    int unidadesPorArticulo =
                            unidadesActuales / cantidadActual;

                    int unidadesNuevas = Math.multiplyExact(
                            unidadesPorArticulo, nuevaCantidad);

                    int diferencia =
                            unidadesNuevas - unidadesActuales;

                    int disponibles = consultarDisponibles(
                            conexion, idProducto);

                    if (diferencia > 0 && diferencia > disponibles) {
                        throw new SQLException(
                                "Existencias insuficientes del producto "
                                + idProducto + ". Disponibles: "
                                + disponibles);
                    }

                    nuevasUnidades.put(idProducto, unidadesNuevas);
                }

                // Actualizar la cantidad del detalle
                String sqlActualizarDetalle = """
                        UPDATE detalle_reservas
                        SET cantidad = ?
                        WHERE id_detalle_reserva = ?
                            AND id_reserva = ?
                        """;

                try (PreparedStatement ps =
                        conexion.prepareStatement(sqlActualizarDetalle)) {

                    ps.setInt(1, nuevaCantidad);
                    ps.setInt(2, idDetalle);
                    ps.setInt(3, idReserva);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo modificar el detalle");
                    }
                }

                // Actualizar las unidades fisicas reservadas
                String sqlActualizarProductos = """
                        UPDATE reserva_productos
                        SET cantidad = ?
                        WHERE id_detalle_reserva = ?
                            AND id_producto = ?
                        """;

                try (PreparedStatement ps =
                        conexion.prepareStatement(sqlActualizarProductos)) {

                    for (Map.Entry<Integer, Integer> producto
                            : nuevasUnidades.entrySet()) {

                        ps.setInt(1, producto.getValue());
                        ps.setInt(2, idDetalle);
                        ps.setInt(3, producto.getKey());

                        if (ps.executeUpdate() != 1) {
                            throw new SQLException(
                                    "No se pudieron actualizar las unidades");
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

    public void renovarReserva(int idReserva, int idCaja,
            int idUsuario) throws SQLException {

        String sql = """
                UPDATE reservas
                SET fecha_expiracion = DATE_ADD(
                    NOW(), INTERVAL 10 MINUTE)
                WHERE id_reserva = ?
                    AND id_caja = ?
                    AND id_usuario = ?
                    AND estado = 'ACTIVA'
                    AND fecha_expiracion > NOW()
                """;

        try (Connection conexion = ConexionMariaDB.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idReserva);
            ps.setInt(2, idCaja);
            ps.setInt(3, idUsuario);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "No se pudo renovar la reserva");
            }
        }
    }

    public int expirarReservas() throws SQLException {

        String sql = """
                UPDATE reservas
                SET estado = 'EXPIRADA'
                WHERE estado = 'ACTIVA'
                    AND fecha_expiracion <= NOW()
                """;

        try (Connection conexion = ConexionMariaDB.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            return ps.executeUpdate();
        }
    }

    private void validarPropietario(Connection conexion,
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

}