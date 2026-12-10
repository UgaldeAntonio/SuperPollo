package com.superpollo.servicio;

import com.superpollo.modelo.Usuario;
import com.superpollo.repositorio.UsuarioRepository;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Inicio y cierre de sesion (HU-01).
 *
 * CA1: recibe usuario y contrasena.
 * CA2: mensaje claro cuando los datos son incorrectos.
 * CA3: el rol del usuario (y sus permisos) se toma de la base de datos.
 */
public class AutenticacionService {

    public static final String MENSAJE_INCORRECTO =
        "Usuario o contraseña incorrectos. Verifique sus datos.";

    private static final int MAX_INTENTOS = 5;
    private static final long BLOQUEO_MS = 30_000;

    private static String hashFalso;

    private final UsuarioRepository repositorio =
        new UsuarioRepository();

    // Control sencillo de intentos fallidos por usuario (en memoria)
    private final Map<String, Integer> fallos = new HashMap<>();
    private final Map<String, Long> bloqueadoHasta = new HashMap<>();

    public static final String TIPO_ADMINISTRADOR = "ADMINISTRADOR";
    public static final String TIPO_CAJERO = "CAJERO";

    public Usuario iniciarSesion(String nombreUsuario,
                                 String contrasena)
            throws SQLException {

        return iniciarSesion(nombreUsuario, contrasena, null);
    }

    /**
     * @param tipoEsperado TIPO_ADMINISTRADOR, TIPO_CAJERO o null.
     *        Es el "Tipo de usuario" que se elige en la pantalla de
     *        login; debe coincidir con el rol real guardado en la BD.
     */
    public Usuario iniciarSesion(String nombreUsuario,
                                 String contrasena,
                                 String tipoEsperado)
            throws SQLException {

        if (nombreUsuario == null || nombreUsuario.isBlank()
                || contrasena == null || contrasena.isEmpty()) {

            throw new AutenticacionException(
                "Ingresa tu usuario y contraseña."
            );
        }

        String clave = nombreUsuario.trim().toLowerCase();

        verificarBloqueo(clave);

        Usuario usuario =
            repositorio.buscarPorNombreUsuario(nombreUsuario.trim());

        // Si el usuario no existe se calcula un hash de todos modos,
        // para que el tiempo de respuesta no revele si existe.
        String hashAComparar = (usuario != null)
            ? usuario.getContrasenaHash()
            : obtenerHashFalso();

        boolean correcta =
            SeguridadService.verificar(contrasena, hashAComparar);

        if (usuario == null || !correcta) {
            registrarFallo(clave);
            throw new AutenticacionException(MENSAJE_INCORRECTO);
        }

        if (!usuario.isActivo()) {
            throw new AutenticacionException(
                "Esta cuenta está dada de baja. "
                + "Contacta al administrador."
            );
        }

        // CA3: el acceso depende del tipo de usuario (rol real en la BD)
        if (tipoEsperado != null) {

            boolean esperaAdmin = TIPO_ADMINISTRADOR.equals(tipoEsperado);

            if (esperaAdmin != usuario.esAdministrador()) {
                throw new AutenticacionException(
                    "Este usuario no tiene perfil de "
                    + (esperaAdmin ? "Administrador" : "Cajero")
                    + ". Verifique el tipo de usuario."
                );
            }
        }

        fallos.remove(clave);
        bloqueadoHasta.remove(clave);

        Sesion.getInstancia().iniciar(usuario);

        return usuario;
    }

    public void cerrarSesion() {
        Sesion.getInstancia().cerrar();
    }

    private void verificarBloqueo(String clave) {

        Long hasta = bloqueadoHasta.get(clave);

        if (hasta == null) {
            return;
        }

        long restante = hasta - System.currentTimeMillis();

        if (restante > 0) {
            throw new AutenticacionException(
                "Demasiados intentos fallidos. Espera "
                + (restante / 1000 + 1) + " segundos."
            );
        }

        bloqueadoHasta.remove(clave);
        fallos.remove(clave);
    }

    private void registrarFallo(String clave) {

        int total = fallos.merge(clave, 1, Integer::sum);

        if (total >= MAX_INTENTOS) {
            bloqueadoHasta.put(
                clave, System.currentTimeMillis() + BLOQUEO_MS
            );
        }
    }

    private static synchronized String obtenerHashFalso() {

        if (hashFalso == null) {
            hashFalso = SeguridadService.generarHash("sin-usuario-1");
        }

        return hashFalso;
    }
}
