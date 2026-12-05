package com.superpollo.repositorio;

import com.superpollo.configuracion.ConexionMariaDB;
import com.superpollo.modelo.Combo;
import com.superpollo.modelo.ComboDetalle;
import com.superpollo.modelo.ProductoBasico;

import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a las tablas combos y combo_detalle.
 * En MariaDB los precios son DECIMAL(10,2) y las fechas son DATE.
 */
public class ComboRepository {

    public List<Combo> listar() throws SQLException {

        List<Combo> combos = new ArrayList<>();

        String sql = """
            SELECT id_combo, nombre, descripcion, precio_combo,
                   fecha_inicio, fecha_fin, activo
            FROM combos
            ORDER BY activo DESC, nombre
            """;

        try (Connection conexion = ConexionMariaDB.conectar();
             Statement sentencia = conexion.createStatement();
             ResultSet rs = sentencia.executeQuery(sql)) {

            while (rs.next()) {
                combos.add(mapear(rs));
            }

            for (Combo combo : combos) {
                combo.setDetalles(
                    cargarDetalles(conexion, combo.getId())
                );
            }
        }

        return combos;
    }

    public Combo buscarPorId(int idCombo) throws SQLException {

        String sql = """
            SELECT id_combo, nombre, descripcion, precio_combo,
                   fecha_inicio, fecha_fin, activo
            FROM combos
            WHERE id_combo = ?
            """;

        try (Connection conexion = ConexionMariaDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idCombo);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                Combo combo = mapear(rs);
                combo.setDetalles(cargarDetalles(conexion, idCombo));
                return combo;
            }
        }
    }

    public List<ProductoBasico> listarProductosActivos()
            throws SQLException {

        List<ProductoBasico> productos = new ArrayList<>();

        String sql = """
            SELECT id_producto, nombre
            FROM productos
            WHERE activo = 1
            ORDER BY nombre
            """;

        try (Connection conexion = ConexionMariaDB.conectar();
             Statement sentencia = conexion.createStatement();
             ResultSet rs = sentencia.executeQuery(sql)) {

            while (rs.next()) {
                productos.add(new ProductoBasico(
                    rs.getInt("id_producto"),
                    rs.getString("nombre")
                ));
            }
        }

        return productos;
    }

    /** Hay otro combo con ese nombre (ignorando mayusculas)? */
    public boolean existeNombre(String nombre, int idExcluido)
            throws SQLException {

        String sql = """
            SELECT 1 FROM combos
            WHERE LOWER(nombre) = LOWER(?) AND id_combo <> ?
            """;

        try (Connection conexion = ConexionMariaDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setInt(2, idExcluido);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insertar(Combo combo) throws SQLException {

        String sql = """
            INSERT INTO combos
                (nombre, descripcion, precio_combo,
                 fecha_inicio, fecha_fin, activo)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (Connection conexion = ConexionMariaDB.conectar()) {

            conexion.setAutoCommit(false);

            try {
                int idCombo;

                try (PreparedStatement ps = conexion.prepareStatement(
                         sql, Statement.RETURN_GENERATED_KEYS)) {

                    asignarCampos(ps, combo);
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                "No se obtuvo el ID del combo"
                            );
                        }

                        idCombo = rs.getInt(1);
                    }
                }

                insertarDetalles(conexion, idCombo, combo);

                conexion.commit();
                combo.setId(idCombo);

                return idCombo;

            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    public void actualizar(Combo combo) throws SQLException {

        String sql = """
            UPDATE combos
            SET nombre = ?, descripcion = ?, precio_combo = ?,
                fecha_inicio = ?, fecha_fin = ?, activo = ?
            WHERE id_combo = ?
            """;

        try (Connection conexion = ConexionMariaDB.conectar()) {

            conexion.setAutoCommit(false);

            try {
                try (PreparedStatement ps =
                         conexion.prepareStatement(sql)) {

                    asignarCampos(ps, combo);
                    ps.setInt(7, combo.getId());

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                            "No se encontró el combo a modificar"
                        );
                    }
                }

                // La composicion se reemplaza completa
                try (PreparedStatement ps = conexion.prepareStatement(
                        "DELETE FROM combo_detalle WHERE id_combo = ?")) {

                    ps.setInt(1, combo.getId());
                    ps.executeUpdate();
                }

                insertarDetalles(conexion, combo.getId(), combo);

                conexion.commit();

            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    /** Los combos no se borran: pueden tener ventas registradas. */
    public void cambiarEstado(int idCombo, boolean activo)
            throws SQLException {

        String sql = "UPDATE combos SET activo = ? WHERE id_combo = ?";

        try (Connection conexion = ConexionMariaDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, activo ? 1 : 0);
            ps.setInt(2, idCombo);

            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se encontró el combo");
            }
        }
    }

    // ---------- auxiliares ----------

    private void asignarCampos(PreparedStatement ps, Combo combo)
            throws SQLException {

        ps.setString(1, combo.getNombre());
        ps.setString(2, combo.getDescripcion());
        ps.setBigDecimal(3,
            combo.getPrecio().setScale(2, RoundingMode.HALF_UP));

        ps.setDate(4, combo.getFechaInicio() == null
            ? null : Date.valueOf(combo.getFechaInicio()));

        ps.setDate(5, combo.getFechaFin() == null
            ? null : Date.valueOf(combo.getFechaFin()));

        ps.setInt(6, combo.isActivo() ? 1 : 0);
    }

    private void insertarDetalles(Connection conexion, int idCombo,
                                  Combo combo) throws SQLException {

        String sql = """
            INSERT INTO combo_detalle (id_combo, id_producto, cantidad)
            VALUES (?, ?, ?)
            """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            for (ComboDetalle detalle : combo.getDetalles()) {

                ps.setInt(1, idCombo);
                ps.setInt(2, detalle.getIdProducto());
                ps.setInt(3, detalle.getCantidad());
                ps.executeUpdate();
            }
        }
    }

    private List<ComboDetalle> cargarDetalles(Connection conexion,
                                              int idCombo)
            throws SQLException {

        List<ComboDetalle> detalles = new ArrayList<>();

        String sql = """
            SELECT cd.id_combo_det, cd.id_producto,
                   p.nombre, cd.cantidad
            FROM combo_detalle cd
            INNER JOIN productos p
                ON cd.id_producto = p.id_producto
            WHERE cd.id_combo = ?
            ORDER BY p.nombre
            """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idCombo);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    detalles.add(new ComboDetalle(
                        rs.getInt("id_combo_det"),
                        rs.getInt("id_producto"),
                        rs.getString("nombre"),
                        rs.getInt("cantidad")
                    ));
                }
            }
        }

        return detalles;
    }

    private Combo mapear(ResultSet rs) throws SQLException {

        Date inicio = rs.getDate("fecha_inicio");
        Date fin = rs.getDate("fecha_fin");

        return new Combo(
            rs.getInt("id_combo"),
            rs.getString("nombre"),
            rs.getString("descripcion"),
            rs.getBigDecimal("precio_combo"),
            inicio == null ? null : inicio.toLocalDate(),
            fin == null ? null : fin.toLocalDate(),
            rs.getInt("activo") == 1
        );
    }
}
