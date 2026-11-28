package com.superpollo;

import com.superpollo.configuracion.DatosIniciales;
import com.superpollo.configuracion.InicializadorBD;
import com.superpollo.modelo.Permiso;
import com.superpollo.modelo.Usuario;
import com.superpollo.servicio.AutenticacionException;
import com.superpollo.servicio.AutenticacionService;
import com.superpollo.servicio.Sesion;

/**
 * Prueba de inicio de sesion y permisos (HU-01).
 */
public class PruebaLogin {

    public static void main(String[] args) throws Exception {

        InicializadorBD.inicializar();
        DatosIniciales.sembrar();

        AutenticacionService auth = new AutenticacionService();
        Sesion sesion = Sesion.getInstancia();

        // CA1 + CA3: administrador
        Usuario admin = auth.iniciarSesion("admin", "Admin123");
        System.out.println("Admin: " + admin + " | rol = "
            + admin.getRol());
        System.out.println("  puede administrar combos? "
            + sesion.tienePermiso(Permiso.ADMINISTRAR_COMBOS));
        auth.cerrarSesion();

        // CA3: cajero (permisos limitados)
        Usuario cajero = auth.iniciarSesion("cajero", "Cajero123");
        System.out.println("Cajero: " + cajero + " | rol = "
            + cajero.getRol());
        System.out.println("  puede vender? "
            + sesion.tienePermiso(Permiso.REGISTRAR_VENTAS));
        System.out.println("  puede ver reportes? "
            + sesion.tienePermiso(Permiso.CONSULTAR_REPORTES));
        auth.cerrarSesion();
        System.out.println("Sesion activa tras cerrar? "
            + sesion.haySesionActiva());

        // CA2: datos incorrectos
        try {
            auth.iniciarSesion("admin", "mala");
            System.out.println("ERROR: debio rechazar la contrasena");

        } catch (AutenticacionException e) {
            System.out.println("Rechazado correctamente: "
                + e.getMessage());
        }

        try {
            auth.iniciarSesion("no_existe", "Algo123");
            System.out.println("ERROR: debio rechazar el usuario");

        } catch (AutenticacionException e) {
            System.out.println("Rechazado correctamente: "
                + e.getMessage());
        }
    }
}
