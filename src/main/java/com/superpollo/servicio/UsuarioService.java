package com.superpollo.servicio;

import com.superpollo.modelo.Permiso;
import com.superpollo.modelo.Rol;
import com.superpollo.modelo.Usuario;
import com.superpollo.repositorio.RolRepository;
import com.superpollo.repositorio.UsuarioRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Administracion de usuarios (solo para el Administrador).
 */
public class UsuarioService {

    private static final Pattern PATRON_USUARIO =
        Pattern.compile("[A-Za-z0-9._]{3,30}");

    private final UsuarioRepository usuarios = new UsuarioRepository();
    private final RolRepository roles = new RolRepository();

    public List<Usuario> listar() throws SQLException {
        exigirAdministrador();
        return usuarios.listar();
    }

    public List<Rol> listarRoles() throws SQLException {
        exigirAdministrador();
        return roles.listar();
    }

    public int crear(String nombreCompleto, String nombreUsuario,
                     String contrasena, Rol rol) throws SQLException {

        exigirAdministrador();

        validarDatos(nombreCompleto, rol);

        if (nombreUsuario == null
                || !PATRON_USUARIO.matcher(nombreUsuario.trim())
                    .matches()) {

            throw new IllegalArgumentException(
                "El usuario debe tener de 3 a 30 caracteres "
                + "(letras, números, punto o guion bajo)"
            );
        }

        SeguridadService.validarContrasena(contrasena);

        String usuario = nombreUsuario.trim();

        if (usuarios.buscarPorNombreUsuario(usuario) != null) {
            throw new IllegalArgumentException(
                "Ya existe un usuario con ese nombre"
            );
        }

        return usuarios.insertar(
            rol.getId(), nombreCompleto.trim(), usuario,
            SeguridadService.generarHash(contrasena)
        );
    }

    public void actualizar(Usuario usuario, String nombreCompleto,
                           Rol nuevoRol) throws SQLException {

        exigirAdministrador();

        validarDatos(nombreCompleto, nuevoRol);

        // No se puede quitar el rol de administrador al ultimo
        if (usuario.esAdministrador() && usuario.isActivo()
                && !nuevoRol.esAdministrador()
                && usuarios.contarAdministradoresActivos() <= 1) {

            throw new IllegalArgumentException(
                "Debe existir al menos un administrador activo"
            );
        }

        usuarios.actualizarDatos(
            usuario.getId(), nuevoRol.getId(), nombreCompleto.trim()
        );
    }

    public void cambiarContrasena(Usuario usuario,
                                  String nuevaContrasena)
            throws SQLException {

        exigirAdministrador();

        SeguridadService.validarContrasena(nuevaContrasena);

        usuarios.actualizarContrasena(
            usuario.getId(),
            SeguridadService.generarHash(nuevaContrasena)
        );
    }

    public void cambiarEstado(Usuario usuario, boolean activo)
            throws SQLException {

        exigirAdministrador();

        if (!activo) {

            Usuario actual = Sesion.getInstancia().getUsuario();

            if (actual.getId() == usuario.getId()) {
                throw new IllegalArgumentException(
                    "No puedes dar de baja tu propia cuenta"
                );
            }

            if (usuario.esAdministrador()
                    && usuarios.contarAdministradoresActivos() <= 1) {

                throw new IllegalArgumentException(
                    "Debe existir al menos un administrador activo"
                );
            }
        }

        usuarios.cambiarEstado(usuario.getId(), activo);
    }

    private void validarDatos(String nombreCompleto, Rol rol) {

        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException(
                "El nombre completo es obligatorio"
            );
        }

        if (nombreCompleto.trim().length() > 100) {
            throw new IllegalArgumentException(
                "El nombre es demasiado largo (máximo 100)"
            );
        }

        if (rol == null) {
            throw new IllegalArgumentException(
                "Selecciona un rol"
            );
        }
    }

    private void exigirAdministrador() {
        Sesion.getInstancia()
            .exigirPermiso(Permiso.ADMINISTRAR_USUARIOS);
    }
}
