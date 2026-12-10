package com.superpollo.modelo;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Rol de acceso (Administrador o Empleado/cajero).
 * Los permisos se calculan a partir del nombre del rol, de modo
 * que no se necesita ninguna tabla extra en la base de datos.
 */
public class Rol {

    // Nombres tal como estan en la tabla roles de MariaDB
    public static final String ADMINISTRADOR = "ADMINISTRADOR";
    public static final String CAJERO = "CAJERO";

    private final int id;
    private final String nombre;
    private final String descripcion;
    private final Set<Permiso> permisos;

    public Rol(int id, String nombre, String descripcion) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.permisos = calcularPermisos(nombre);
    }

    private static Set<Permiso> calcularPermisos(String nombre) {

        // El administrador gestiona todo, pero NO vende: el modulo de
        // ventas (reservas) solo acepta usuarios con rol CAJERO.
        if (ADMINISTRADOR.equalsIgnoreCase(nombre)) {
            return Collections.unmodifiableSet(
                EnumSet.complementOf(EnumSet.of(Permiso.REGISTRAR_VENTAS))
            );
        }

        // "Empleado" se acepta como sinonimo de Cajero
        if (CAJERO.equalsIgnoreCase(nombre)
                || "Empleado".equalsIgnoreCase(nombre)) {

            return Collections.unmodifiableSet(EnumSet.of(
                Permiso.REGISTRAR_VENTAS,
                Permiso.CONSULTAR_PRODUCTOS
            ));
        }

        return Collections.unmodifiableSet(
            EnumSet.noneOf(Permiso.class)
        );
    }

    public boolean tienePermiso(Permiso permiso) {
        return permisos.contains(permiso);
    }

    public boolean esAdministrador() {
        return ADMINISTRADOR.equalsIgnoreCase(nombre);
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Set<Permiso> getPermisos() {
        return permisos;
    }

    /** Nombre para mostrar en pantalla: "Administrador" o "Cajero". */
    public String getNombreVisible() {

        if (esAdministrador()) {
            return "Administrador";
        }

        if (tienePermiso(Permiso.REGISTRAR_VENTAS)) {
            return "Cajero";
        }

        return nombre;
    }

    @Override
    public String toString() {
        return getNombreVisible();
    }
}
