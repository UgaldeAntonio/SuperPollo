
package com.superpollo.repositorio;

import com.superpollo.configuracion.ConexionBD;
import com.superpollo.modelo.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoriaRepository {

    public int guardar(Categoria categoria) throws SQLException {

        validar(categoria);

        String sql = """
                INSERT INTO categorias
                (nombre, descripcion, activo)
                VALUES (?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, categoria.getNombre().trim());
            ps.setString(2, categoria.getDescripcion());
            ps.setBoolean(3, categoria.isActivo());

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "No se pudo registrar la categoría."
                );
            }

            try (ResultSet claves = ps.getGeneratedKeys()) {

                if (claves.next()) {
                    int id = claves.getInt(1);
                    categoria.setIdCategoria(id);
                    return id;
                }

                throw new SQLException(
                        "No se obtuvo el ID de la categoría."
                );
            }
        }
    }

    public boolean actualizar(Categoria categoria)
            throws SQLException {

        validar(categoria);

        String sql = """
                UPDATE categorias
                SET nombre = ?, descripcion = ?, activo = ?
                WHERE id_categoria = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, categoria.getNombre().trim());
            ps.setString(2, categoria.getDescripcion());
            ps.setBoolean(3, categoria.isActivo());
            ps.setInt(4, categoria.getIdCategoria());

            return ps.executeUpdate() == 1;
        }
    }

    public Optional<Categoria> buscarPorId(int id)
            throws SQLException {

        String sql = """
                SELECT id_categoria, nombre, descripcion, activo
                FROM categorias
                WHERE id_categoria = ?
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

    public List<Categoria> listarTodas() throws SQLException {

        String sql = """
                SELECT id_categoria, nombre, descripcion, activo
                FROM categorias
                ORDER BY nombre
                """;

        List<Categoria> categorias = new ArrayList<>();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categorias.add(mapear(rs));
            }
        }

        return categorias;
    }

    public List<Categoria> listarActivas() throws SQLException {

        String sql = """
                SELECT id_categoria, nombre, descripcion, activo
                FROM categorias
                WHERE activo = 1
                ORDER BY nombre
                """;

        List<Categoria> categorias = new ArrayList<>();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categorias.add(mapear(rs));
            }
        }

        return categorias;
    }

    public boolean cambiarEstado(int id, boolean activo)
            throws SQLException {

        String sql = """
                UPDATE categorias
                SET activo = ?
                WHERE id_categoria = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setBoolean(1, activo);
            ps.setInt(2, id);

            return ps.executeUpdate() == 1;
        }
    }

    private Categoria mapear(ResultSet rs) throws SQLException {

        return new Categoria(
                rs.getInt("id_categoria"),
                rs.getString("nombre"),
                rs.getString("descripcion"),
                rs.getBoolean("activo")
        );
    }

    private void validar(Categoria categoria) {

        if (categoria == null) {
            throw new IllegalArgumentException(
                    "La categoría no puede ser nula."
            );
        }

        if (categoria.getNombre() == null
                || categoria.getNombre().isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre de la categoría es obligatorio."
            );
        }

        if (categoria.getNombre().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "El nombre supera los 100 caracteres."
            );
        }
    }
}
