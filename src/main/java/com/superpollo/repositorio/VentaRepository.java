package com.superpollo.repositorio;

import com.superpollo.modelo.Venta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import com.superpollo.modelo.DetalleVenta;
import java.sql.Types;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import com.superpollo.configuracion.ConexionSQLite;

public class VentaRepository {

    private long aCentavos(BigDecimal importe) {
        return importe.movePointRight(2).longValueExact();
    }

    private int insertarVenta(Connection conexion, Venta venta)
            throws SQLException {

        String sql = """
            INSERT INTO ventas (
                folio_ticket, id_usuario, fecha_hora,
                subtotal, total, metodo_pago,
                monto_recibido, cambio, estado
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING id_venta
            """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, venta.getFolioTicket());
            ps.setInt(2, venta.getIdUsuario());
            ps.setString(3, venta.getFecha().toString());
            ps.setLong(4, aCentavos(venta.getSubtotal()));
            ps.setLong(5, aCentavos(venta.getTotal()));
            ps.setString(6, venta.getMetodoPago());
            ps.setLong(7, aCentavos(venta.getEfectivoRecibido()));
            ps.setLong(8, aCentavos(venta.getCambio()));
            ps.setString(9, venta.getEstado());

            try (ResultSet resultado = ps.executeQuery()) {

                if (resultado.next()) {
                    return resultado.getInt("id_venta");
                }

                throw new SQLException("No se obtuvo el ID de la venta");
            }
        }
    }
    private void insertarDetalle(Connection conexion, int idVenta,
                             DetalleVenta detalle) throws SQLException {

    String sql = """
        INSERT INTO detalle_ventas (
            id_venta, id_producto, id_combo,
            cantidad, precio_unitario, subtotal
        )
        VALUES (?, ?, ?, ?, ?, ?)
        """;

    try (PreparedStatement ps = conexion.prepareStatement(sql)) {

        ps.setInt(1, idVenta);

        if (detalle.getIdProducto() != null) {
            ps.setInt(2, detalle.getIdProducto());
        } else {
            ps.setNull(2, Types.INTEGER);
        }

        if (detalle.getIdCombo() != null) {
            ps.setInt(3, detalle.getIdCombo());
        } else {
            ps.setNull(3, Types.INTEGER);
        }

        ps.setInt(4, detalle.getCantidad());
        ps.setLong(5, aCentavos(detalle.getPrecioUnitario()));
        ps.setLong(6, aCentavos(detalle.getSubtotal()));

        if (ps.executeUpdate() != 1) {
            throw new SQLException(
                "No se pudo registrar el detalle"
            );
        }
    }
}
private Map<Integer, Integer> obtenerProductosCombo(
        Connection conexion, int idCombo) throws SQLException {

    String sql = """
        SELECT id_producto, cantidad
        FROM combo_detalle
        WHERE id_combo = ?
        """;

    Map<Integer, Integer> productos = new HashMap<>();

    try (PreparedStatement ps = conexion.prepareStatement(sql)) {

        ps.setInt(1, idCombo);

        try (ResultSet resultado = ps.executeQuery()) {

            while (resultado.next()) {

                productos.put(
                    resultado.getInt("id_producto"),
                    resultado.getInt("cantidad")
                );
            }
        }
    }

    if (productos.isEmpty()) {
        throw new SQLException("El combo no contiene productos");
    }

    return productos;
}
private Map<Integer, Integer> calcularProductosRequeridos(
        Connection conexion, List<DetalleVenta> detalles)
        throws SQLException {

    Map<Integer, Integer> requeridos = new HashMap<>();

    for (DetalleVenta detalle : detalles) {

        if (detalle.getIdProducto() != null) {

            requeridos.merge(
                detalle.getIdProducto(),
                detalle.getCantidad(),
                Math::addExact
            );

        } else {

            Map<Integer, Integer> productosCombo =
                obtenerProductosCombo(
                    conexion, detalle.getIdCombo()
                );

            for (Map.Entry<Integer, Integer> producto
                    : productosCombo.entrySet()) {

                int cantidadTotal = Math.multiplyExact(
                    producto.getValue(),
                    detalle.getCantidad()
                );

                requeridos.merge(
                    producto.getKey(),
                    cantidadTotal,
                    Math::addExact
                );
            }
        }
    }

    return requeridos;
}
private void validarUsuario(Connection conexion, int idUsuario)
        throws SQLException {

    String sql = """
        SELECT id_usuario
        FROM usuarios
        WHERE id_usuario = ? AND activo = 1
        """;

    try (PreparedStatement ps = conexion.prepareStatement(sql)) {

        ps.setInt(1, idUsuario);

        try (ResultSet resultado = ps.executeQuery()) {

            if (!resultado.next()) {
                throw new SQLException(
                    "El usuario no existe o está inactivo"
                );
            }
        }
    }
}
private void validarPrecios(Connection conexion,
        List<DetalleVenta> detalles) throws SQLException {

    for (DetalleVenta detalle : detalles) {

        String sql;
        int id;

        if (detalle.getIdProducto() != null) {

            sql = """
                SELECT precio_unitario AS precio
                FROM productos
                WHERE id_producto = ? AND activo = 1
                """;

            id = detalle.getIdProducto();

        } else {

            sql = """
                SELECT precio_combo AS precio
                FROM combos
                WHERE id_combo = ? AND activo = 1
                AND (fecha_inicio IS NULL
                     OR fecha_inicio <= date('now', 'localtime'))
                AND (fecha_fin IS NULL
                     OR fecha_fin >= date('now', 'localtime'))
                """;

            id = detalle.getIdCombo();
        }

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet resultado = ps.executeQuery()) {

                if (!resultado.next()) {
                    throw new SQLException(
                        "Producto o combo no disponible"
                    );
                }

                long precioBD = resultado.getLong("precio");

                if (precioBD != aCentavos(detalle.getPrecioUnitario())) {
                    throw new SQLException(
                        "El precio ha cambiado. Actualice el carrito"
                    );
                }
            }
        }
    }
}
private int descontarExistencias(Connection conexion,
        int idProducto, int cantidad) throws SQLException {

    String sql = """
        UPDATE productos
        SET stock_actual = stock_actual - ?
        WHERE id_producto = ?
        AND activo = 1
        AND stock_actual >= ?
        RETURNING stock_actual
        """;

    try (PreparedStatement ps = conexion.prepareStatement(sql)) {

        ps.setInt(1, cantidad);
        ps.setInt(2, idProducto);
        ps.setInt(3, cantidad);

        try (ResultSet resultado = ps.executeQuery()) {

            if (!resultado.next()) {
                throw new SQLException(
                    "Existencias insuficientes o producto no disponible. ID: "
                    + idProducto
                );
            }

            return resultado.getInt("stock_actual");
        }
    }
}
private void registrarMovimiento(Connection conexion,
        Venta venta, int idProducto, int cantidad,
        int stockNuevo) throws SQLException {

    String sql = """
        INSERT INTO movimientos_inventario (
            id_producto, id_usuario, tipo_movimiento,
            cantidad, stock_anterior, stock_nuevo,
            fecha_hora, observaciones
        )
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;

    try (PreparedStatement ps = conexion.prepareStatement(sql)) {

        ps.setInt(1, idProducto);
        ps.setInt(2, venta.getIdUsuario());
        ps.setString(3, "SALIDA");
        ps.setInt(4, cantidad);
        ps.setInt(5, stockNuevo + cantidad);
        ps.setInt(6, stockNuevo);
        ps.setString(7, venta.getFecha().toString());
        ps.setString(8, "Venta: " + venta.getFolioTicket());

        if (ps.executeUpdate() != 1) {
            throw new SQLException(
                "No se pudo registrar el movimiento de inventario"
            );
        }
    }
}
public void guardarVenta(Venta venta, List<DetalleVenta> detalles)
        throws SQLException {

    try (Connection conexion = ConexionSQLite.conectar()) {

        conexion.setAutoCommit(false);

        try {

            validarUsuario(conexion, venta.getIdUsuario());

            validarPrecios(conexion, detalles);

            Map<Integer, Integer> requeridos =
                calcularProductosRequeridos(conexion, detalles);

            int idVenta = insertarVenta(conexion, venta);

            for (DetalleVenta detalle : detalles) {
                insertarDetalle(conexion, idVenta, detalle);
            }

            for (Map.Entry<Integer, Integer> producto
                    : requeridos.entrySet()) {

                int idProducto = producto.getKey();
                int cantidad = producto.getValue();

                int stockNuevo = descontarExistencias(
                    conexion, idProducto, cantidad
                );

                registrarMovimiento(
                    conexion, venta, idProducto,
                    cantidad, stockNuevo
                );
            }

            conexion.commit();

            venta.setIdVenta(idVenta);

        } catch (SQLException | RuntimeException e) {

            conexion.rollback();
            throw e;
        }
    }
}
}