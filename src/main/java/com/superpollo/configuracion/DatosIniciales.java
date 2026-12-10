package com.superpollo.configuracion;

import com.superpollo.modelo.Rol;
import com.superpollo.repositorio.RolRepository;
import com.superpollo.repositorio.UsuarioRepository;
import com.superpollo.servicio.SeguridadService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Crea (solo si faltan) los roles, las cajas y los usuarios iniciales
 * para poder entrar al sistema desde la primera ejecucion.
 *
 * Usuarios iniciales (cambiar las contrasenas al entregar el sistema):
 *   admin  / Admin123   -> ADMINISTRADOR
 *   cajero / Cajero123  -> CAJERO
 *
 * Es seguro ejecutarlo varias veces: no duplica nada.
 */
public class DatosIniciales {

    public static final String ADMIN_USUARIO = "admin";
    
    public static final String CAJERO_USUARIO = "cajero";


    private static final RolRepository ROLES = new RolRepository();
    private static final UsuarioRepository USUARIOS =
        new UsuarioRepository();

    public static void sembrar() throws SQLException {

        // Mismo orden e ids que datos_prueba_mariadb.sql (1 = admin, 2 = cajero)
        insertarRol(Rol.ADMINISTRADOR,
            "Administra productos, inventario, combos, "
            + "usuarios y reportes");
        insertarRol(Rol.CAJERO,
            "Registra ventas y consulta productos");

        for (int i = 1; i <= 3; i++) {
            insertarCaja("Caja " + i);
        }

        if (USUARIOS.buscarPorNombreUsuario(ADMIN_USUARIO) == null) {

            String contrasena =
                    System.getenv("SUPERPOLLO_ADMIN_PASSWORD");

            if (contrasena == null || contrasena.length() < 12
                    || contrasena.isBlank()) {

                throw new SQLException(
                        "Configura SUPERPOLLO_ADMIN_PASSWORD "
                        + "con al menos 12 caracteres");
            }

            crearUsuarioSiNoExiste(
                    "Administrador del sistema",
                    ADMIN_USUARIO,
                    contrasena,
                    Rol.ADMINISTRADOR
            );
        }
    }

    // INSERT IGNORE: si ya existe (nombre UNIQUE) no hace nada
    private static void insertarRol(String nombre, String descripcion)
            throws SQLException {

        ejecutar("INSERT IGNORE INTO roles (nombre_rol, descripcion) "
            + "VALUES (?, ?)", nombre, descripcion);
    }

    private static void insertarCaja(String nombre) throws SQLException {

        ejecutar("INSERT IGNORE INTO cajas (nombre) VALUES (?)", nombre);
    }

    private static void ejecutar(String sql, String... valores)
            throws SQLException {

        try (Connection conexion = ConexionMariaDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            for (int i = 0; i < valores.length; i++) {
                ps.setString(i + 1, valores[i]);
            }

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
