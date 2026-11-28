package com.superpollo.repositorio;

import com.superpollo.configuracion.ConexionSQLite;
import com.superpollo.modelo.Combo;
import com.superpollo.modelo.ComboDetalle;
import com.superpollo.modelo.ProductoBasico;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a las tablas combos y combo_detalle.
 * Los precios se guardan en centavos (INTEGER), igual que el resto
 * del sistema: $250.00 se guarda como 25000.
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

        try (Connection conexion = ConexionSQLite.conectar();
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

        try (Connection conexion = ConexionSQLite.conectar();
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

        try (Connection conexion = ConexionSQLite.conectar();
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

        try (Connection conexion = ConexionSQLite.conectar();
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
            RETURNING id_combo
            """;

        try (Connection conexion = ConexionSQLite.conectar()) {

            conexion.setAutoCommit(false);

            try {
                int idCombo;

                try (PreparedStatement ps =
                         conexion.prepareStatement(sql)) {

                    asignarCampos(ps, combo);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                "No se obtuvo el ID del combo"
                            );
                        }

                        idCombo = rs.getInt("id_combo");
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

        try (Connection conexion = ConexionSQLite.conectar()) {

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

        try (Connection conexion = ConexionSQLite.conectar();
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
        ps.setLong(3, aCentavos(combo.getPrecio()));

        ps.setString(4, combo.getFechaInicio() == null
            ? null : combo.getFechaInicio().toString());

        ps.setString(5, combo.getFechaFin() == null
            ? null : combo.getFechaFin().toString());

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

        String inicio = rs.getString("fecha_inicio");
        String fin = rs.getString("fecha_fin");

        return new Combo(
            rs.getInt("id_combo"),
            rs.getString("nombre"),
            rs.getString("descripcion"),
            BigDecimal.valueOf(rs.getLong("precio_combo"), 2),
            (inicio == null || inicio.isBlank())
                ? null : LocalDate.parse(inicio),
            (fin == null || fin.isBlank())
                ? null : LocalDate.parse(fin),
            rs.getInt("activo") == 1
        );
    }

    private long aCentavos(BigDecimal importe) {
        return importe.setScale(2, RoundingMode.HALF_UP)
            .movePointRight(2).longValueExact();
    }
}
