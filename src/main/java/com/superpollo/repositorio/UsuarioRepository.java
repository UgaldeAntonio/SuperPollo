package com.superpollo.repositorio;

import com.superpollo.configuracion.ConexionMariaDB;
import com.superpollo.modelo.Rol;
import com.superpollo.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UsuarioRepository {

    private static final String SELECT_BASE = """
        SELECT u.id_usuario, u.id_rol, u.nombre_completo,
               u.nombre_usuario, u.contrasena_hash, u.activo,
               r.nombre_rol, r.descripcion AS descripcion_rol
        FROM usuarios u
        INNER JOIN roles r ON u.id_rol = r.id_rol
        """;

    private Usuario mapear(ResultSet rs) throws SQLException {

        Rol rol = new Rol(
            rs.getInt("id_rol"),
            rs.getString("nombre_rol"),
            rs.getString("descripcion_rol")
        );

        return new Usuario(
            rs.getInt("id_usuario"),
            rol,
            rs.getString("nombre_completo"),
            rs.getString("nombre_usuario"),
            rs.getString("contrasena_hash"),
            rs.getInt("activo") == 1
        );
    }

    public Usuario buscarPorNombreUsuario(String nombreUsuario)
            throws SQLException {

        String sql = SELECT_BASE + " WHERE u.nombre_usuario = ?";

        try (Connection conexion = ConexionMariaDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, nombreUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public Usuario buscarPorId(int idUsuario) throws SQLException {

        String sql = SELECT_BASE + " WHERE u.id_usuario = ?";

        try (Connection conexion = ConexionMariaDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Usuario> listar() throws SQLException {

        List<Usuario> usuarios = new ArrayList<>();

        String sql = SELECT_BASE
            + " ORDER BY u.activo DESC, u.nombre_completo";

        try (Connection conexion = ConexionMariaDB.conectar();
             Statement sentencia = conexion.createStatement();
             ResultSet rs = sentencia.executeQuery(sql)) {

            while (rs.next()) {
                usuarios.add(mapear(rs));
            }
        }

        return usuarios;
    }

    public int insertar(int idRol, String nombreCompleto,
                        String nombreUsuario, String hash)
            throws SQLException {

        String sql = """
            INSERT INTO usuarios
                (id_rol, nombre_completo, nombre_usuario,
                 contrasena_hash, activo)
            VALUES (?, ?, ?, ?, 1)
            """;

        try (Connection conexion = ConexionMariaDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, idRol);
            ps.setString(2, nombreCompleto);
            ps.setString(3, nombreUsuario);
            ps.setString(4, hash);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }

                throw new SQLException(
                    "No se obtuvo el ID del usuario"
                );
            }
        }
    }

    public void actualizarDatos(int idUsuario, int idRol,
                                String nombreCompleto)
            throws SQLException {

        String sql = """
            UPDATE usuarios
            SET id_rol = ?, nombre_completo = ?
            WHERE id_usuario = ?
            """;

        ejecutarActualizacion(sql, idRol, nombreCompleto, idUsuario);
    }

    public void actualizarContrasena(int idUsuario, String hash)
            throws SQLException {

        String sql = """
            UPDATE usuarios SET contrasena_hash = ?
            WHERE id_usuario = ?
            """;

        ejecutarActualizacion(sql, hash, idUsuario);
    }

    public void cambiarEstado(int idUsuario, boolean activo)
            throws SQLException {

        String sql = """
            UPDATE usuarios SET activo = ?
            WHERE id_usuario = ?
            """;

        ejecutarActualizacion(sql, activo ? 1 : 0, idUsuario);
    }

    public int contarAdministradoresActivos() throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM usuarios u
            INNER JOIN roles r ON u.id_rol = r.id_rol
            WHERE u.activo = 1 AND UPPER(r.nombre_rol) = 'ADMINISTRADOR'
            """;

        try (Connection conexion = ConexionMariaDB.conectar();
             Statement sentencia = conexion.createStatement();
             ResultSet rs = sentencia.executeQuery(sql)) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private void ejecutarActualizacion(String sql, Object... valores)
            throws SQLException {

        try (Connection conexion = ConexionMariaDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            for (int i = 0; i < valores.length; i++) {
                ps.setObject(i + 1, valores[i]);
            }

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                    "No se encontró el usuario a modificar"
                );
            }
        }
    }
}
