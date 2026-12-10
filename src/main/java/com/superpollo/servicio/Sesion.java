package com.superpollo.servicio;

import com.superpollo.modelo.Permiso;
import com.superpollo.modelo.Usuario;

/**
 * Guarda quien tiene la sesion abierta y valida sus permisos.
 * Se usa desde cualquier modulo:
 *
 *   Sesion.getInstancia().exigirPermiso(Permiso.CONSULTAR_REPORTES);
 */
public final class Sesion {

    private static final Sesion INSTANCIA = new Sesion();

    private Usuario usuarioActual;

    private Sesion() {
    }

    public static Sesion getInstancia() {
        return INSTANCIA;
    }

    public synchronized void iniciar(Usuario usuario) {

        if (usuario == null) {
            throw new IllegalArgumentException("Usuario no válido");
        }

        this.usuarioActual = usuario;
    }

    public synchronized void cerrar() {
        this.usuarioActual = null;
    }

    public synchronized boolean haySesionActiva() {
        return usuarioActual != null;
    }

    public synchronized Usuario getUsuario() {
        return usuarioActual;
    }

    public synchronized boolean tienePermiso(Permiso permiso) {
        return usuarioActual != null
            && usuarioActual.tienePermiso(permiso);
    }

    /** Lanza SecurityException si no hay sesion o falta el permiso. */
    public synchronized void exigirPermiso(Permiso permiso) {

        if (usuarioActual == null) {
            throw new SecurityException(
                "Debes iniciar sesión para continuar"
            );
        }

        if (!usuarioActual.tienePermiso(permiso)) {
            throw new SecurityException(
                "No tienes permiso para: "
                + permiso.getDescripcion().toLowerCase()
            );
        }
    }
}
