package com.superpollo.repositorio;

import com.superpollo.configuracion.ConexionMariaDB;
import com.superpollo.modelo.Rol;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class RolRepository {

    public List<Rol> listar() throws SQLException {

        List<Rol> roles = new ArrayList<>();

        String sql = """
            SELECT id_rol, nombre_rol, descripcion
            FROM roles
            ORDER BY nombre_rol
            """;

        try (Connection conexion = ConexionMariaDB.conectar();
             Statement sentencia = conexion.createStatement();
             ResultSet rs = sentencia.executeQuery(sql)) {

            while (rs.next()) {
                roles.add(new Rol(
                    rs.getInt("id_rol"),
                    rs.getString("nombre_rol"),
                    rs.getString("descripcion")
                ));
            }
        }

        return roles;
    }

    public Rol buscarPorNombre(String nombre) throws SQLException {

        String sql = """
            SELECT id_rol, nombre_rol, descripcion
            FROM roles
            WHERE UPPER(nombre_rol) = UPPER(?)
            """;

        try (Connection conexion = ConexionMariaDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, nombre);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Rol(
                        rs.getInt("id_rol"),
                        rs.getString("nombre_rol"),
                        rs.getString("descripcion")
                    );
                }
            }
        }

        return null;
    }
}
