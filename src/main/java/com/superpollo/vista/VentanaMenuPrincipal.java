package com.superpollo.vista;

import com.superpollo.configuracion.ConfiguracionCaja;
import com.superpollo.modelo.Permiso;
import com.superpollo.modelo.Usuario;
import com.superpollo.servicio.AutenticacionService;
import com.superpollo.servicio.Sesion;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Menu principal y navegacion entre modulos.
 * Solo muestra los modulos que el rol del usuario puede usar.
 *
 * Para integrar un modulo de otro companero basta con que exista la
 * clase de la ventana (ver crearModulos): si no existe todavia, el boton
 * avisa que el modulo aun no esta integrado.
 */
public class VentanaMenuPrincipal extends JFrame {

    private static final Color AZUL = new Color(131, 200, 235);
    private static final Color GRIS = new Color(230, 230, 230);
    private static final Color MORADO = new Color(120, 75, 176);

    private final Usuario usuario;
    private final AutenticacionService autenticacion =
        new AutenticacionService();

    // Ventanas abiertas, para no duplicarlas y poder cerrarlas al salir
    private final Map<String, JFrame> abiertas = new LinkedHashMap<>();

    private static class Modulo {

        final String titulo;
        final String descripcion;
        final Permiso permiso;
        final Supplier<JFrame> fabrica;

        Modulo(String titulo, String descripcion, Permiso permiso,
               Supplier<JFrame> fabrica) {

            this.titulo = titulo;
            this.descripcion = descripcion;
            this.permiso = permiso;
            this.fabrica = fabrica;
        }
    }

    public VentanaMenuPrincipal(Usuario usuario) {

        this.usuario = usuario;

        setTitle("SuperPollo - Menú principal");
        setSize(1000, 620);
        setMinimumSize(new Dimension(850, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salirDelSistema();
            }
        });

        crearEncabezado();
        crearMenuLateral();
        crearContenido();
    }

    // ------------------------------------------------------------
    // Modulos del sistema
    // ------------------------------------------------------------

    private List<Modulo> crearModulos() {

        List<Modulo> modulos = new ArrayList<>();

        modulos.add(new Modulo(
            "Ventas", "Registrar ventas, cobrar y generar tickets",
            Permiso.REGISTRAR_VENTAS,
            () -> new VentanaVentas(
                usuario.getId(), usuario.getNombreCompleto(),
                ConfiguracionCaja.idCaja()
            )
        ));

        // Modulos de otros integrantes: se cargan por nombre de clase.
        // Si aun no existen, se avisa sin romper el sistema.
        modulos.add(new Modulo(
            "Productos", "Consultar y administrar productos",
            Permiso.CONSULTAR_PRODUCTOS,
            () -> crearPorNombre("com.superpollo.vista.VentanaProductos")
        ));

        modulos.add(new Modulo(
            "Inventario", "Existencias, entradas y stock mínimo",
            Permiso.GESTIONAR_INVENTARIO,
            () -> crearPorNombre("com.superpollo.vista.VentanaInventario")
        ));

        modulos.add(new Modulo(
            "Combos", "Registrar y actualizar combos y promociones",
            Permiso.ADMINISTRAR_COMBOS,
            VentanaCombos::new
        ));

        modulos.add(new Modulo(
            "Reportes", "Ventas diarias, semanales y mensuales",
            Permiso.CONSULTAR_REPORTES,
            VentanaReportes::new
        ));

        modulos.add(new Modulo(
            "Usuarios", "Altas, bajas y roles del personal",
            Permiso.ADMINISTRAR_USUARIOS,
            VentanaUsuarios::new
        ));

        return modulos;
    }

    /**
     * Crea una ventana a partir del nombre de su clase. Acepta un
     * constructor sin parametros o uno con (int idUsuario, String nombre).
     * Devuelve null si la clase todavia no existe.
     */
    private JFrame crearPorNombre(String nombreClase) {

        try {
            Class<?> clase = Class.forName(nombreClase);

            try {
                return (JFrame) clase.getConstructor().newInstance();

            } catch (NoSuchMethodException e) {
                return (JFrame) clase
                    .getConstructor(int.class, String.class)
                    .newInstance(
                        usuario.getId(), usuario.getNombreCompleto()
                    );
            }

        } catch (ClassNotFoundException e) {
            return null;

        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(
                "No se pudo abrir " + nombreClase + ": "
                + e.getCause(), e
            );
        }
    }

    private void abrirModulo(Modulo modulo) {

        try {
            Sesion.getInstancia().exigirPermiso(modulo.permiso);

            JFrame existente = abiertas.get(modulo.titulo);

            if (existente != null && existente.isDisplayable()) {
                existente.setState(JFrame.NORMAL);
                existente.toFront();
                return;
            }

            JFrame ventana = modulo.fabrica.get();

            if (ventana == null) {
                JOptionPane.showMessageDialog(
                    this,
                    "El módulo \"" + modulo.titulo
                        + "\" todavía no está integrado al sistema.",
                    "Módulo no disponible",
                    JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            abiertas.put(modulo.titulo, ventana);
            ventana.setVisible(true);

        } catch (SecurityException e) {

            JOptionPane.showMessageDialog(
                this, e.getMessage(), "Acceso denegado",
                JOptionPane.WARNING_MESSAGE
            );

        } catch (RuntimeException e) {

            JOptionPane.showMessageDialog(
                this,
                "No se pudo abrir el módulo:\n" + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ------------------------------------------------------------
    // Interfaz
    // ------------------------------------------------------------

    private void crearEncabezado() {

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(AZUL);
        encabezado.setPreferredSize(new Dimension(0, 65));
        encabezado.setBorder(
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        );

        JLabel sucursal = new JLabel(
            "<html>Tolcayuca Hidalgo<br>Caja #"
            + ConfiguracionCaja.idCaja() + "</html>"
        );
        sucursal.setFont(new Font("Arial", Font.BOLD, 12));
        sucursal.setPreferredSize(new Dimension(180, 0));

        JLabel titulo = new JLabel(
            "Pollería \"Super pollos\"", SwingConstants.CENTER
        );
        titulo.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel datos = new JLabel(
            "<html><div style='text-align:right'>"
            + escapar(usuario.getEtiquetaEncabezado())
            + "<br>Turno No. 1<br>Modo Local</div></html>"
        );
        datos.setFont(new Font("Arial", Font.PLAIN, 12));
        datos.setPreferredSize(new Dimension(200, 0));
        datos.setHorizontalAlignment(SwingConstants.RIGHT);

        encabezado.add(sucursal, BorderLayout.WEST);
        encabezado.add(titulo, BorderLayout.CENTER);
        encabezado.add(datos, BorderLayout.EAST);

        add(encabezado, BorderLayout.NORTH);
    }

    private void crearMenuLateral() {

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Color.WHITE);
        menu.setPreferredSize(new Dimension(100, 0));
        menu.setBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 3, MORADO)
        );

        JButton btnCerrarSesion = crearBotonMenu("Cerrar sesión");
        JButton btnSalir = crearBotonMenu("Salir");

        btnCerrarSesion.addActionListener(e -> cerrarSesion());
        btnSalir.addActionListener(e -> salirDelSistema());

        menu.add(Box.createVerticalGlue());
        menu.add(btnCerrarSesion);
        menu.add(Box.createVerticalStrut(10));
        menu.add(btnSalir);
        menu.add(Box.createVerticalStrut(15));

        add(menu, BorderLayout.WEST);
    }

    private void crearContenido() {

        JPanel contenido = new JPanel(new BorderLayout(10, 15));
        contenido.setBackground(GRIS);
        contenido.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel bienvenida = new JLabel(
            "Bienvenido, " + usuario.getNombreCompleto()
        );
        bienvenida.setFont(new Font("Arial", Font.BOLD, 20));

        JLabel rol = new JLabel(
            "Perfil: " + usuario.getRol().getNombreVisible()
            + "  |  Selecciona un módulo para comenzar"
        );
        rol.setFont(new Font("Arial", Font.PLAIN, 13));
        rol.setForeground(Color.DARK_GRAY);

        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        textos.add(bienvenida);
        textos.add(rol);

        JPanel rejilla = new JPanel(new GridLayout(0, 3, 15, 15));
        rejilla.setOpaque(false);

        for (Modulo modulo : crearModulos()) {

            if (usuario.tienePermiso(modulo.permiso)) {
                rejilla.add(crearTarjeta(modulo));
            }
        }

        JPanel contenedorRejilla = new JPanel(new BorderLayout());
        contenedorRejilla.setOpaque(false);
        contenedorRejilla.add(rejilla, BorderLayout.NORTH);

        contenido.add(textos, BorderLayout.NORTH);
        contenido.add(contenedorRejilla, BorderLayout.CENTER);

        add(contenido, BorderLayout.CENTER);
    }

    private JButton crearTarjeta(Modulo modulo) {

        JButton boton = new JButton(
            "<html><div style='text-align:center; width:200px'>"
            + "<b style='font-size:15px'>" + modulo.titulo + "</b>"
            + "<br><span style='font-size:11px'>"
            + modulo.descripcion + "</span></div></html>"
        );

        boton.setBackground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setPreferredSize(new Dimension(240, 110));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MORADO, 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        boton.addActionListener(e -> abrirModulo(modulo));

        return boton;
    }

    private JButton crearBotonMenu(String texto) {

        JButton boton = new JButton(texto);
        boton.setFont(new Font("Arial", Font.BOLD, 12));
        boton.setBackground(Color.WHITE);
        boton.setForeground(Color.DARK_GRAY);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setMaximumSize(new Dimension(95, 55));
        boton.setAlignmentX(Component.CENTER_ALIGNMENT);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setMargin(new Insets(5, 2, 5, 2));
        return boton;
    }

    // ------------------------------------------------------------
    // Cierre de sesion
    // ------------------------------------------------------------

    private void cerrarSesion() {

        int respuesta = JOptionPane.showConfirmDialog(
            this, "¿Deseas cerrar tu sesión?", "Cerrar sesión",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE
        );

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        if (!cerrarVentanasAbiertas()) {
            return;
        }
        autenticacion.cerrarSesion();
        dispose();

        new VentanaLogin().setVisible(true);
    }

    private void salirDelSistema() {

        int respuesta = JOptionPane.showConfirmDialog(
            this, "¿Deseas cerrar la sesión y salir del sistema?",
            "Salir", JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        if (!cerrarVentanasAbiertas()) {
            return;
        }
        autenticacion.cerrarSesion();
        dispose();
        System.exit(0);
    }

    private boolean cerrarVentanasAbiertas() {

        // Cerrar primero ventas para liberar las reservas.
        for (JFrame ventana : new ArrayList<>(abiertas.values())) {

            if (ventana instanceof VentanaVentas
                    && ventana.isDisplayable()) {

                ventana.dispatchEvent(
                    new WindowEvent(
                        ventana,
                        WindowEvent.WINDOW_CLOSING
                    )
                );

                // Si se cancelo el cierre o fallo la liberacion,
                // mantener la sesion activa.
                if (ventana.isDisplayable()) {
                    return false;
                }
            }
        }

        // Cerrar las ventanas restantes.
        for (JFrame ventana : new ArrayList<>(abiertas.values())) {
            ventana.dispose();
        }

        abiertas.clear();

        return true;
    }

    private static String escapar(String texto) {

        return texto.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;");
    }
}
