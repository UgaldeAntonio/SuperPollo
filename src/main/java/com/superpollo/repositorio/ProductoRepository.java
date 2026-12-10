
package com.superpollo.repositorio;

import com.superpollo.configuracion.ConexionBD;
import com.superpollo.modelo.Producto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductoRepository {

    public int guardar(Producto producto) throws SQLException {

        validar(producto);

        String sqlProducto = """
                INSERT INTO productos
                (id_categoria, codigo_barras, nombre,
                descripcion, precio_unitario, activo)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        String sqlInventario = """
                INSERT INTO inventario
                (id_producto, stock_actual, stock_minimo)
                VALUES (?, 0, 0)
                """;

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                int idProducto;

                // Registrar el producto.
                try (PreparedStatement ps =
                            conexion.prepareStatement(
                                    sqlProducto,
                                    Statement.RETURN_GENERATED_KEYS)) {

                    asignarParametros(ps, producto);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo registrar el producto."
                        );
                    }

                    try (ResultSet claves = ps.getGeneratedKeys()) {

                        if (!claves.next()) {
                            throw new SQLException(
                                    "No se obtuvo el ID del producto."
                            );
                        }
                    idProducto = claves.getInt(1);
                }
            }

                // Crear el inventario del nuevo producto.
                try (PreparedStatement ps =
                            conexion.prepareStatement(sqlInventario)) {

                    ps.setInt(1, idProducto);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                            "No se pudo inicializar el inventario."
                        );
                    }
                }

                // Confirmar ambas operaciones.
                conexion.commit();

                producto.setIdProducto(idProducto);

                return idProducto;

            } catch (SQLException | RuntimeException e) {

                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }

                throw e;
            }
        }
    }


    public boolean actualizar(Producto producto)
            throws SQLException {

        validar(producto);

        String sql = """
                UPDATE productos
                SET id_categoria = ?,
                    codigo_barras = ?,
                    nombre = ?,
                    descripcion = ?,
                    precio_unitario = ?,
                    activo = ?
                WHERE id_producto = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            asignarParametros(ps, producto);
            ps.setInt(7, producto.getIdProducto());

            return ps.executeUpdate() == 1;
        }
    }

    public Optional<Producto> buscarPorId(int id)
            throws SQLException {

        String sql = """
                SELECT *
                FROM productos
                WHERE id_producto = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }
        }

        return Optional.empty();
    }

    public Optional<Producto> buscarPorCodigoBarras(String codigo)
            throws SQLException {

        if (codigo == null || codigo.isBlank()) {
            return Optional.empty();
        }

        String sql = """
                SELECT *
                FROM productos
                WHERE codigo_barras = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }
        }

        return Optional.empty();
    }

    public List<Producto> listarTodos() throws SQLException {

        String sql = """
                SELECT *
                FROM productos
                ORDER BY nombre
                """;

        return ejecutarLista(sql);
    }

    public List<Producto> listarActivos() throws SQLException {

        String sql = """
                SELECT *
                FROM productos
                WHERE activo = 1
                ORDER BY nombre
                """;

        return ejecutarLista(sql);
    }

    public List<Producto> listarPorCategoria(int idCategoria)
            throws SQLException {

        String sql = """
                SELECT *
                FROM productos
                WHERE id_categoria = ?
                ORDER BY nombre
                """;

        List<Producto> productos = new ArrayList<>();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idCategoria);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    productos.add(mapear(rs));
                }
            }
        }

        return productos;
    }

    public List<Producto> buscarPorNombre(String nombre)
            throws SQLException {

        String sql = """
                SELECT *
                FROM productos
                WHERE nombre LIKE ?
                ORDER BY nombre
                """;

        List<Producto> productos = new ArrayList<>();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, "%" + nombre.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    productos.add(mapear(rs));
                }
            }
        }

        return productos;
    }

    public boolean cambiarEstado(int id, boolean activo)
            throws SQLException {

        String sql = """
                UPDATE productos
                SET activo = ?
                WHERE id_producto = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setBoolean(1, activo);
            ps.setInt(2, id);

            return ps.executeUpdate() == 1;
        }
    }

    private List<Producto> ejecutarLista(String sql)
            throws SQLException {

        List<Producto> productos = new ArrayList<>();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                productos.add(mapear(rs));
            }
        }

        return productos;
    }

    private Producto mapear(ResultSet rs) throws SQLException {

        BigDecimal precio = rs.getBigDecimal("precio_unitario");

        return new Producto(
            rs.getInt("id_producto"),
            rs.getInt("id_categoria"),
            rs.getString("codigo_barras"),
            rs.getString("nombre"),
            rs.getString("descripcion"),
            precio,
            rs.getBoolean("activo")
        );
    }

    private void asignarParametros(
            PreparedStatement ps, Producto producto)
            throws SQLException {

        ps.setInt(1, producto.getIdCategoria());

        String codigo = producto.getCodigoBarras();

        if (codigo == null || codigo.isBlank()) {
        ps.setNull(2, Types.VARCHAR);
        } else {
        ps.setString(2, codigo.trim());
        }

        ps.setString(3, producto.getNombre().trim());
        ps.setString(4, producto.getDescripcion());

        ps.setBigDecimal(
            5,
            producto.getPrecioUnitario()
                    .setScale(2, RoundingMode.UNNECESSARY)
        );

        ps.setBoolean(6, producto.isActivo());
    }

    private long aCentavos(BigDecimal precio) {

            return precio.setScale(2, RoundingMode.UNNECESSARY)
                    .movePointRight(2)
                    .longValueExact();
    }

    private void validar(Producto producto) {

        if (producto == null) {
            throw new IllegalArgumentException(
                    "El producto no puede ser nulo."
            );
        }

        if (producto.getIdCategoria() <= 0) {
            throw new IllegalArgumentException(
                    "Selecciona una categoría válida."
            );
        }

        if (producto.getNombre() == null
                || producto.getNombre().isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del producto es obligatorio."
            );
        }

        if (producto.getNombre().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "El nombre supera los 100 caracteres."
            );
        }

        if (producto.getCodigoBarras() != null
                && producto.getCodigoBarras().trim().length() > 50) {
            throw new IllegalArgumentException(
                    "El código de barras supera los 50 caracteres."
            );
        }

        BigDecimal precio = producto.getPrecioUnitario();

        if (precio == null || precio.signum() <= 0) {
            throw new IllegalArgumentException(
                "El precio debe ser mayor que cero."
            );
        }

        if (precio.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                 "El precio solo admite dos decimales."
            );
        }

        if (precio.compareTo(
                new BigDecimal("99999999.99")) > 0) {
            throw new IllegalArgumentException(
                "El precio supera el importe permitido."
            );
        }
    }
}
