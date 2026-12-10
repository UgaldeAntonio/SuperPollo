package com.superpollo;

import com.superpollo.configuracion.DatosIniciales;
import com.superpollo.configuracion.InicializadorMariaDB;
import com.superpollo.modelo.Permiso;
import com.superpollo.modelo.Usuario;
import com.superpollo.servicio.AutenticacionException;
import com.superpollo.servicio.AutenticacionService;
import com.superpollo.servicio.Sesion;

/**
 * Prueba de inicio de sesion y permisos (HU-01) contra MariaDB.
 */
public class PruebaLogin {

    public static void main(String[] args) throws Exception {

        InicializadorMariaDB.inicializar();
        DatosIniciales.sembrar();

        AutenticacionService auth = new AutenticacionService();
        Sesion sesion = Sesion.getInstancia();

        // CA1 + CA3: administrador
        Usuario admin = auth.iniciarSesion(
            "admin", "Admin123", AutenticacionService.TIPO_ADMINISTRADOR);
        System.out.println("Admin: " + admin + " | rol = " + admin.getRol());
        System.out.println("  puede administrar combos? "
            + sesion.tienePermiso(Permiso.ADMINISTRAR_COMBOS));
        auth.cerrarSesion();

        // CA3: cajero (permisos limitados)
        Usuario cajero = auth.iniciarSesion(
            "cajero", "Cajero123", AutenticacionService.TIPO_CAJERO);
        System.out.println("Cajero: " + cajero + " | rol = " + cajero.getRol());
        System.out.println("  puede vender? "
            + sesion.tienePermiso(Permiso.REGISTRAR_VENTAS));
        System.out.println("  puede ver reportes? "
            + sesion.tienePermiso(Permiso.CONSULTAR_REPORTES));
        auth.cerrarSesion();
        System.out.println("Sesion activa tras cerrar? "
            + sesion.haySesionActiva());

        // CA2: datos incorrectos
        probarRechazo(auth, "admin", "mala", null);
        probarRechazo(auth, "no_existe", "Algo123", null);

        // CA3: tipo de usuario que no corresponde
        probarRechazo(auth, "cajero", "Cajero123",
            AutenticacionService.TIPO_ADMINISTRADOR);
        probarRechazo(auth, "admin", "Admin123",
            AutenticacionService.TIPO_CAJERO);
    }

    private static void probarRechazo(AutenticacionService auth,
            String usuario, String clave, String tipo) throws Exception {

        try {
            auth.iniciarSesion(usuario, clave, tipo);
            System.out.println("ERROR: debio rechazar a " + usuario);

        } catch (AutenticacionException e) {
            System.out.println("Rechazado correctamente: "
                + e.getMessage());
        }
    }
}
