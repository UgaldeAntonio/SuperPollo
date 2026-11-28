package com.superpollo.vista;

import com.superpollo.modelo.Usuario;
import com.superpollo.servicio.AutenticacionException;
import com.superpollo.servicio.AutenticacionService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * HU-01 - Inicio de sesion.
 */
public class VentanaLogin extends JFrame {

    private static final Color AZUL = new Color(131, 200, 235);
    private static final Color GRIS = new Color(230, 230, 230);
    private static final Color NARANJA = new Color(244, 119, 32);
    private static final Color ROJO_FONDO = new Color(253, 226, 226);
    private static final Color ROJO_TEXTO = new Color(176, 30, 30);

    private JTextField txtUsuario;
    private JPasswordField txtContrasena;
    private JCheckBox chkMostrar;
    private JLabel lblError;
    private JButton btnIniciar;
    private JButton btnLimpiar;

    private final AutenticacionService autenticacion =
        new AutenticacionService();

    public VentanaLogin() {

        setTitle("SuperPollo - Inicio de sesión");
        setSize(760, 560);
        setMinimumSize(new Dimension(620, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        crearEncabezado();
        crearContenido();

        // Enter = iniciar sesion
        getRootPane().setDefaultButton(btnIniciar);
    }

    private void crearEncabezado() {

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(AZUL);
        encabezado.setPreferredSize(new Dimension(0, 65));
        encabezado.setBorder(
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        );

        JLabel sucursal = new JLabel(
            "<html>Tolcayuca Hidalgo<br>Caja #1</html>"
        );
        sucursal.setFont(new Font("Arial", Font.BOLD, 12));
        sucursal.setPreferredSize(new Dimension(180, 0));

        JLabel titulo = new JLabel(
            "Pollería \"Super pollos\"", SwingConstants.CENTER
        );
        titulo.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel modo = new JLabel(
            "<html>Sistema de Acceso<br>Modo Local</html>"
        );
        modo.setFont(new Font("Arial", Font.PLAIN, 12));
        modo.setPreferredSize(new Dimension(180, 0));
        modo.setHorizontalAlignment(SwingConstants.RIGHT);

        encabezado.add(sucursal, BorderLayout.WEST);
        encabezado.add(titulo, BorderLayout.CENTER);
        encabezado.add(modo, BorderLayout.EAST);

        add(encabezado, BorderLayout.NORTH);
    }

    private void crearContenido() {

        JPanel fondo = new JPanel(new GridBagLayout());
        fondo.setBackground(GRIS);

        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(200, 200, 200)
            ),
            BorderFactory.createEmptyBorder(22, 30, 22, 30)
        ));
        tarjeta.setPreferredSize(new Dimension(400, 400));

        JLabel titulo = new JLabel("INICIO DE SESIÓN");
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitulo = new JLabel("Control de acceso");
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitulo.setForeground(Color.GRAY);
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtUsuario = new JTextField();
        txtContrasena = new JPasswordField();
        txtContrasena.setEchoChar('\u2022');
        dimensionarCampo(txtUsuario);
        dimensionarCampo(txtContrasena);

        chkMostrar = new JCheckBox("Mostrar contraseña");
        chkMostrar.setOpaque(false);
        chkMostrar.setAlignmentX(Component.LEFT_ALIGNMENT);
        chkMostrar.addActionListener(e ->
            txtContrasena.setEchoChar(
                chkMostrar.isSelected() ? (char) 0 : '\u2022'
            )
        );

        lblError = new JLabel(" ");
        lblError.setOpaque(true);
        lblError.setBackground(ROJO_FONDO);
        lblError.setForeground(ROJO_TEXTO);
        lblError.setFont(new Font("Arial", Font.PLAIN, 12));
        lblError.setBorder(
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        );
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblError.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        lblError.setVisible(false);

        btnIniciar = new JButton("INICIAR SESIÓN");
        btnIniciar.setBackground(NARANJA);
        btnIniciar.setForeground(Color.WHITE);
        btnIniciar.setFont(new Font("Arial", Font.BOLD, 12));
        btnIniciar.setFocusPainted(false);
        btnIniciar.addActionListener(e -> iniciarSesion());

        btnLimpiar = new JButton("Limpiar datos");
        btnLimpiar.setBackground(Color.GRAY);
        btnLimpiar.setForeground(Color.WHITE);
        btnLimpiar.setFont(new Font("Arial", Font.BOLD, 12));
        btnLimpiar.setFocusPainted(false);
        btnLimpiar.addActionListener(e -> limpiar());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        botones.setOpaque(false);
        botones.setAlignmentX(Component.LEFT_ALIGNMENT);
        botones.add(btnIniciar);
        botones.add(btnLimpiar);

        JLabel pie = new JLabel(
            "Universidad Politécnica Metropolitana de Hidalgo (UPMH)"
        );
        pie.setFont(new Font("Arial", Font.PLAIN, 10));
        pie.setForeground(Color.GRAY);
        pie.setAlignmentX(Component.CENTER_ALIGNMENT);

        tarjeta.add(titulo);
        tarjeta.add(subtitulo);
        tarjeta.add(Box.createVerticalStrut(18));
        tarjeta.add(crearEtiqueta("Usuario"));
        tarjeta.add(txtUsuario);
        tarjeta.add(Box.createVerticalStrut(10));
        tarjeta.add(crearEtiqueta("Contraseña"));
        tarjeta.add(txtContrasena);
        tarjeta.add(chkMostrar);
        tarjeta.add(Box.createVerticalStrut(10));
        tarjeta.add(lblError);
        tarjeta.add(Box.createVerticalStrut(14));
        tarjeta.add(botones);
        tarjeta.add(Box.createVerticalGlue());
        tarjeta.add(pie);

        fondo.add(tarjeta);
        add(fondo, BorderLayout.CENTER);
    }

    private JLabel crearEtiqueta(String texto) {

        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font("Arial", Font.BOLD, 13));
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);
        return etiqueta;
    }

    private void dimensionarCampo(JTextField campo) {

        campo.setFont(new Font("Arial", Font.PLAIN, 14));
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        campo.setPreferredSize(new Dimension(300, 32));
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void iniciarSesion() {

        ocultarError();

        char[] caracteres = txtContrasena.getPassword();
        String contrasena = new String(caracteres);
        java.util.Arrays.fill(caracteres, '\0');

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        btnIniciar.setEnabled(false);

        try {
            Usuario usuario = autenticacion.iniciarSesion(
                txtUsuario.getText(), contrasena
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

    private void limpiar() {

        txtUsuario.setText("");
        txtContrasena.setText("");
        chkMostrar.setSelected(false);
        txtContrasena.setEchoChar('\u2022');
        ocultarError();
        txtUsuario.requestFocusInWindow();
    }

    private void mostrarError(String mensaje) {

        lblError.setText("<html>" + mensaje + "</html>");
        lblError.setVisible(true);
        revalidate();
    }

    private void ocultarError() {

        lblError.setVisible(false);
        revalidate();
    }
}
