package com.superpollo.modelo;

public class Usuario {

    private int id;
    private Rol rol;
    private String nombreCompleto;
    private String nombreUsuario;
    private String contrasenaHash;
    private boolean activo;

    public Usuario(int id, Rol rol, String nombreCompleto,
                   String nombreUsuario, String contrasenaHash,
                   boolean activo) {

        this.id = id;
        this.rol = rol;
        this.nombreCompleto = nombreCompleto;
        this.nombreUsuario = nombreUsuario;
        this.contrasenaHash = contrasenaHash;
        this.activo = activo;
    }

    public boolean tienePermiso(Permiso permiso) {
        return rol != null && rol.tienePermiso(permiso);
    }

    public boolean esAdministrador() {
        return rol != null && rol.esAdministrador();
    }

    /** Texto del encabezado: "Administrador" o "Ismael C. (cajero)". */
    public String getEtiquetaEncabezado() {

        if (esAdministrador()) {
            return "Administrador";
        }

        return nombreCompleto + " ("
            + rol.getNombreVisible().toLowerCase() + ")";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Rol getRol() {
        return rol;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getContrasenaHash() {
        return contrasenaHash;
    }

    public boolean isActivo() {
        return activo;
    }

    // Nunca se imprime el hash de la contrasena
    @Override
    public String toString() {
        return nombreCompleto + " (" + nombreUsuario + ")";
    }
}
