package com.superpollo.vista;

import com.superpollo.configuracion.ConfiguracionCaja;
import com.superpollo.modelo.Usuario;
import com.superpollo.servicio.AutenticacionException;
import com.superpollo.servicio.AutenticacionService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.Arrays;

/**
 * HU-01 - Inicio de sesion (segun el maquetado).
 *
 * CA1: permite ingresar usuario y contrasena.
 * CA2: muestra un mensaje cuando los datos son incorrectos.
 * CA3: permite el acceso segun el tipo de usuario.
 */
public class VentanaLogin extends JFrame {

    private static final Color AZUL = new Color(131, 200, 235);
    private static final Color GRIS = new Color(230, 230, 230);
    private static final Color NARANJA = new Color(244, 119, 32);
    private static final Color MORADO = new Color(120, 75, 176);
    private static final Color ROJO = new Color(200, 40, 40);
    private static final Color ROJO_FONDO = new Color(253, 226, 226);

    private static final String OPCION_ADMIN = "Administrador";
    private static final String OPCION_CAJERO = "Empleado (Cajero)";

    private JTextField txtUsuario;
    private JPasswordField txtContrasena;
    private JButton btnVer;
    private JComboBox<String> cbTipo;
    private JPanel panelError;
    private JLabel lblError;
    private JButton btnIniciar;

    private final AutenticacionService autenticacion =
        new AutenticacionService();

    public VentanaLogin() {

        setTitle("SuperPollo - Inicio de sesión");
        setSize(900, 620);
        setMinimumSize(new Dimension(760, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        crearEncabezado();
        crearMenuLateral();
        crearContenido();

        // Enter = iniciar sesion
        getRootPane().setDefaultButton(btnIniciar);
    }

    // ------------------------------------------------------------
    // Interfaz
    // ------------------------------------------------------------

    private void crearEncabezado() {

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(AZUL);
        encabezado.setPreferredSize(new Dimension(0, 65));
        encabezado.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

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

        JLabel modo = new JLabel(
            "<html><div style='text-align:right'>Sistema de Acceso"
            + "<br>Turno No. 1<br>Modo Local</div></html>"
        );
        modo.setFont(new Font("Arial", Font.PLAIN, 12));
        modo.setPreferredSize(new Dimension(180, 0));
        modo.setHorizontalAlignment(SwingConstants.RIGHT);

        encabezado.add(sucursal, BorderLayout.WEST);
        encabezado.add(titulo, BorderLayout.CENTER);
        encabezado.add(modo, BorderLayout.EAST);

        add(encabezado, BorderLayout.NORTH);
    }

    private void crearMenuLateral() {

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Color.WHITE);
        menu.setPreferredSize(new Dimension(100, 0));
        menu.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 3, MORADO));

        JButton btnIniciarMenu = crearBotonMenu("Iniciar sesión");
        JButton btnSalir = crearBotonMenu("Salir");

        btnIniciarMenu.addActionListener(e -> iniciarSesion());
        btnSalir.addActionListener(e -> System.exit(0));

        menu.add(Box.createVerticalStrut(15));
        menu.add(btnIniciarMenu);
        menu.add(Box.createVerticalGlue());
        menu.add(btnSalir);
        menu.add(Box.createVerticalStrut(15));

        add(menu, BorderLayout.WEST);
    }

    private void crearContenido() {

        JPanel fondo = new JPanel(new GridBagLayout());
        fondo.setBackground(GRIS);

        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 210, 210)),
            BorderFactory.createEmptyBorder(22, 32, 18, 32)
        ));
        tarjeta.setPreferredSize(new Dimension(430, 480));

        JLabel titulo = new JLabel("INICIO DE SESIÓN");
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitulo = new JLabel("HU-01: Control de Acceso");
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitulo.setForeground(Color.DARK_GRAY);
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtUsuario = new CampoConHint("Ej. antonio_campa");
        txtContrasena = new JPasswordField();
        txtContrasena.setEchoChar('\u2022');
        dimensionarCampo(txtUsuario);
        dimensionarCampo(txtContrasena);

        btnVer = new JButton("Ver");
        btnVer.setFocusPainted(false);
        btnVer.setMargin(new Insets(2, 6, 2, 6));
        btnVer.addActionListener(e -> alternarVisibilidad());

        JPanel filaContrasena = new JPanel(new BorderLayout(4, 0));
        filaContrasena.setOpaque(false);
        filaContrasena.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaContrasena.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        filaContrasena.add(txtContrasena, BorderLayout.CENTER);
        filaContrasena.add(btnVer, BorderLayout.EAST);

        panelError = crearPanelError();

        cbTipo = new JComboBox<>(
            new String[]{OPCION_ADMIN, OPCION_CAJERO}
        );
        cbTipo.setSelectedItem(OPCION_CAJERO);
        cbTipo.setAlignmentX(Component.LEFT_ALIGNMENT);
        cbTipo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        btnIniciar = new JButton("INICIAR SESIÓN");
        btnIniciar.setBackground(NARANJA);
        btnIniciar.setForeground(Color.WHITE);
        btnIniciar.setFont(new Font("Arial", Font.BOLD, 12));
        btnIniciar.setFocusPainted(false);
        btnIniciar.addActionListener(e -> iniciarSesion());

        JButton btnLimpiar = new JButton("Limpiar datos");
        btnLimpiar.setBackground(Color.GRAY);
        btnLimpiar.setForeground(Color.WHITE);
        btnLimpiar.setFont(new Font("Arial", Font.BOLD, 12));
        btnLimpiar.setFocusPainted(false);
        btnLimpiar.addActionListener(e -> limpiar());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        botones.setOpaque(false);
        botones.setAlignmentX(Component.LEFT_ALIGNMENT);
        botones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        botones.add(btnIniciar);
        botones.add(btnLimpiar);

        JLabel pie = new JLabel(
            "Universidad Politécnica Metropolitana de Hidalgo (UPMH) "
            + "| Noviembre 2026"
        );
        pie.setFont(new Font("Arial", Font.PLAIN, 10));
        pie.setForeground(Color.GRAY);
        pie.setAlignmentX(Component.CENTER_ALIGNMENT);

        tarjeta.add(titulo);
        tarjeta.add(subtitulo);
        tarjeta.add(Box.createVerticalStrut(18));
        tarjeta.add(crearEtiqueta("Usuario"));
        tarjeta.add(txtUsuario);
        tarjeta.add(Box.createVerticalStrut(12));
        tarjeta.add(crearEtiqueta("Contraseña"));
        tarjeta.add(filaContrasena);
        tarjeta.add(Box.createVerticalStrut(12));
        tarjeta.add(panelError);
        tarjeta.add(Box.createVerticalStrut(12));
        tarjeta.add(crearEtiqueta("Tipo de Usuario"));
        tarjeta.add(cbTipo);
        tarjeta.add(Box.createVerticalStrut(16));
        tarjeta.add(botones);
        tarjeta.add(Box.createVerticalGlue());
        tarjeta.add(pie);

        fondo.add(tarjeta);
        add(fondo, BorderLayout.CENTER);
    }

    // Caja roja con el icono "!" como en el maquetado
    private JPanel crearPanelError() {

        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(ROJO_FONDO);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ROJO),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JLabel icono = new JLabel("!", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ROJO);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        icono.setForeground(Color.WHITE);
        icono.setFont(new Font("Arial", Font.BOLD, 14));
        icono.setPreferredSize(new Dimension(22, 22));

        lblError = new JLabel(" ");
        lblError.setForeground(ROJO);
        lblError.setFont(new Font("Arial", Font.PLAIN, 12));

        JPanel izquierda = new JPanel(new GridBagLayout());
        izquierda.setOpaque(false);
        izquierda.add(icono);

        panel.add(izquierda, BorderLayout.WEST);
        panel.add(lblError, BorderLayout.CENTER);
        panel.setVisible(false);

        return panel;
    }

    private JLabel crearEtiqueta(String texto) {

        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font("Arial", Font.BOLD, 14));
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);
        return etiqueta;
    }

    private void dimensionarCampo(JTextField campo) {

        campo.setFont(new Font("Arial", Font.PLAIN, 14));
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        campo.setPreferredSize(new Dimension(300, 34));
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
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
    // Acciones
    // ------------------------------------------------------------

    private void iniciarSesion() {

        ocultarError();

        char[] caracteres = txtContrasena.getPassword();
        String contrasena = new String(caracteres);
        Arrays.fill(caracteres, '\0');

        String tipo = OPCION_ADMIN.equals(cbTipo.getSelectedItem())
            ? AutenticacionService.TIPO_ADMINISTRADOR
            : AutenticacionService.TIPO_CAJERO;

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        btnIniciar.setEnabled(false);

        try {
            Usuario usuario = autenticacion.iniciarSesion(
                txtUsuario.getText(), contrasena, tipo
            );

            new VentanaMenuPrincipal(usuario).setVisible(true);
            dispose();

        } catch (AutenticacionException e) {

            mostrarError(e.getMessage());
            txtContrasena.setText("");
            txtContrasena.requestFocusInWindow();

        } catch (SQLException e) {

            mostrarError("No se pudo consultar la base de datos: "
                + e.getMessage());

        } finally {
            setCursor(Cursor.getDefaultCursor());
            btnIniciar.setEnabled(true);
        }
    }

    private void alternarVisibilidad() {

        boolean oculta = txtContrasena.getEchoChar() != (char) 0;

        txtContrasena.setEchoChar(oculta ? (char) 0 : '\u2022');
        btnVer.setText(oculta ? "Ocultar" : "Ver");
    }

    private void limpiar() {

        txtUsuario.setText("");
        txtContrasena.setText("");
        txtContrasena.setEchoChar('\u2022');
        btnVer.setText("Ver");
        cbTipo.setSelectedItem(OPCION_CAJERO);
        ocultarError();
        txtUsuario.requestFocusInWindow();
    }

    private void mostrarError(String mensaje) {

        lblError.setText("<html><b>Error:</b> "
            + mensaje.replace("&", "&amp;").replace("<", "&lt;")
            + "</html>");
        panelError.setVisible(true);
        revalidate();
        repaint();
    }

    private void ocultarError() {

        panelError.setVisible(false);
        revalidate();
        repaint();
    }

    /** Campo de texto que muestra una pista gris cuando esta vacio. */
    private static class CampoConHint extends JTextField {

        private final String hint;

        CampoConHint(String hint) {
            this.hint = hint;
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(Color.GRAY);
                g2.setFont(getFont());
                Insets in = getInsets();
                g2.drawString(hint, in.left + 2,
                    (getHeight() + g2.getFontMetrics().getAscent()
                        - g2.getFontMetrics().getDescent()) / 2);
                g2.dispose();
            }
        }
    }
}
