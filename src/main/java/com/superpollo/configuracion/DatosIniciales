package com.superpollo.configuracion;

import com.superpollo.modelo.Rol;
import com.superpollo.repositorio.RolRepository;
import com.superpollo.repositorio.UsuarioRepository;
import com.superpollo.servicio.SeguridadService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Crea los roles y los usuarios iniciales si todavia no existen,
 * para que el sistema se pueda usar desde la primera ejecucion.
 *
 * Usuarios iniciales (cambiar las contrasenas al entregar el sistema):
 *   admin  / Admin123   -> Administrador
 *   cajero / Cajero123  -> Empleado
 */
public class DatosIniciales {

    public static final String ADMIN_USUARIO = "admin";
    public static final String ADMIN_CONTRASENA = "Admin123";
    public static final String CAJERO_USUARIO = "cajero";
    public static final String CAJERO_CONTRASENA = "Cajero123";

    private static final RolRepository ROLES = new RolRepository();
    private static final UsuarioRepository USUARIOS =
        new UsuarioRepository();

    public static void sembrar() throws SQLException {

        // Empleado primero, para que conserve el id 1 que usan
        // los datos de prueba del equipo.
        insertarRol("Empleado",
            "Registra ventas y consulta productos");
        insertarRol("Administrador",
            "Administra productos, inventario, combos, "
            + "usuarios y reportes");

        crearUsuarioSiNoExiste(
            "Administrador del sistema",
            ADMIN_USUARIO, ADMIN_CONTRASENA, Rol.ADMINISTRADOR
        );

        crearUsuarioSiNoExiste(
            "Cajero",
            CAJERO_USUARIO, CAJERO_CONTRASENA, Rol.EMPLEADO
        );
    }

    private static void insertarRol(String nombre, String descripcion)
            throws SQLException {

        String sql = """
            INSERT OR IGNORE INTO roles (nombre_rol, descripcion)
            VALUES (?, ?)
            """;

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setString(2, descripcion);
            ps.executeUpdate();
        }
    }

    private static void crearUsuarioSiNoExiste(String nombreCompleto,
            String usuario, String contrasena, String nombreRol)
            throws SQLException {

        if (USUARIOS.buscarPorNombreUsuario(usuario) != null) {
            return;
        }

        Rol rol = ROLES.buscarPorNombre(nombreRol);

        if (rol == null) {
            throw new SQLException("No existe el rol " + nombreRol);
        }

        USUARIOS.insertar(
            rol.getId(), nombreCompleto, usuario,
            SeguridadService.generarHash(contrasena)
        );
    }
}
