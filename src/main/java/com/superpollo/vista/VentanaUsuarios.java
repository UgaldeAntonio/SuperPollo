package com.superpollo.vista;

import com.superpollo.modelo.Permiso;
import com.superpollo.modelo.Rol;
import com.superpollo.modelo.Usuario;
import com.superpollo.servicio.Sesion;
import com.superpollo.servicio.UsuarioService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Administracion de usuarios y roles (solo Administrador).
 */
public class VentanaUsuarios extends JFrame {

    private static final Color AZUL = new Color(131, 200, 235);
    private static final Color GRIS = new Color(230, 230, 230);
    private static final Color VERDE = new Color(54, 143, 77);
    private static final Color NARANJA = new Color(244, 119, 32);
    private static final Color MORADO = new Color(120, 75, 176);

    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JButton btnEditar;
    private JButton btnContrasena;
    private JButton btnEstado;

    private final UsuarioService servicio = new UsuarioService();
    private List<Usuario> usuarios = new ArrayList<>();

    public VentanaUsuarios() {

        Sesion.getInstancia()
            .exigirPermiso(Permiso.ADMINISTRAR_USUARIOS);

        setTitle("SuperPollo - Usuarios");
        setSize(1000, 600);
        setMinimumSize(new Dimension(850, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        crearEncabezado();
        crearMenuLateral();
        crearContenido();
        cargarUsuarios();
    }

    private void crearEncabezado() {

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(AZUL);
        encabezado.setPreferredSize(new Dimension(0, 65));
        encabezado.setBorder(
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        );

        JLabel sucursal = new JLabel(
            "<html>Tolcayuca Hidalgo<br>Usuarios #1</html>"
        );
        sucursal.setFont(new Font("Arial", Font.BOLD, 12));
        sucursal.setPreferredSize(new Dimension(180, 0));

        JLabel titulo = new JLabel(
            "Pollería \"Super pollos\"", SwingConstants.CENTER
        );
        titulo.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel usuario = new JLabel(
            "<html><div style='text-align:right'>Administrador"
            + "<br>Turno No. 1<br>Modo Local</div></html>"
        );
        usuario.setFont(new Font("Arial", Font.PLAIN, 12));
        usuario.setPreferredSize(new Dimension(180, 0));
        usuario.setHorizontalAlignment(SwingConstants.RIGHT);

        encabezado.add(sucursal, BorderLayout.WEST);
        encabezado.add(titulo, BorderLayout.CENTER);
        encabezado.add(usuario, BorderLayout.EAST);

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

        JButton btnSalir = new JButton("Salir");
        btnSalir.setFont(new Font("Arial", Font.BOLD, 12));
        btnSalir.setBackground(Color.WHITE);
        btnSalir.setForeground(Color.DARK_GRAY);
        btnSalir.setFocusPainted(false);
        btnSalir.setBorderPainted(false);
        btnSalir.setMaximumSize(new Dimension(95, 55));
        btnSalir.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnSalir.addActionListener(e -> dispose());

        menu.add(Box.createVerticalGlue());
        menu.add(btnSalir);
        menu.add(Box.createVerticalStrut(15));

        add(menu, BorderLayout.WEST);
    }

    private void crearContenido() {

        JPanel contenido = new JPanel(new BorderLayout(10, 10));
        contenido.setBackground(GRIS);
        contenido.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel titulo = new JLabel("Usuarios del sistema");
        titulo.setFont(new Font("Arial", Font.BOLD, 18));

        modeloTabla = new DefaultTableModel(
            new Object[]{"ID", "Nombre", "Usuario", "Rol", "Estado"}, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(26);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getColumnModel().getColumn(0).setMaxWidth(60);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarBotones();
            }
        });

        JButton btnNuevo = crearBoton("Nuevo usuario", VERDE);
        btnEditar = crearBoton("Editar", Color.GRAY);
        btnContrasena = crearBoton("Cambiar contraseña", Color.GRAY);
        btnEstado = crearBoton("Dar de baja", NARANJA);

        btnNuevo.addActionListener(e -> nuevoUsuario());
        btnEditar.addActionListener(e -> editarUsuario());
        btnContrasena.addActionListener(e -> cambiarContrasena());
        btnEstado.addActionListener(e -> cambiarEstado());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        botones.setOpaque(false);
        botones.add(btnNuevo);
        botones.add(btnEditar);
        botones.add(btnContrasena);
        botones.add(btnEstado);

        contenido.add(titulo, BorderLayout.NORTH);
        contenido.add(new JScrollPane(tabla), BorderLayout.CENTER);
        contenido.add(botones, BorderLayout.SOUTH);

        add(contenido, BorderLayout.CENTER);
        actualizarBotones();
    }

    // ------------------------------------------------------------
    // Acciones
    // ------------------------------------------------------------

    private void cargarUsuarios() {

        try {
            usuarios = servicio.listar();

        } catch (SQLException e) {
            mostrarError("No se pudieron cargar los usuarios: "
                + e.getMessage());
            return;
        }

        modeloTabla.setRowCount(0);

        for (Usuario u : usuarios) {
            modeloTabla.addRow(new Object[]{
                u.getId(),
                u.getNombreCompleto(),
                u.getNombreUsuario(),
                u.getRol().getNombreVisible(),
                u.isActivo() ? "Activo" : "Baja"
            });
        }

        actualizarBotones();
    }

    private void nuevoUsuario() {

        try {
            List<Rol> roles = servicio.listarRoles();

            JTextField txtNombre = new JTextField();
            JTextField txtUsuario = new JTextField();
            JPasswordField txtClave = new JPasswordField();
            JPasswordField txtConfirmar = new JPasswordField();
            JComboBox<Rol> cbRol = new JComboBox<>(
                roles.toArray(new Rol[0])
            );

            Object[] formulario = {
                "Nombre completo:", txtNombre,
                "Usuario:", txtUsuario,
                "Contraseña (mín. 6, letras y números):", txtClave,
                "Confirmar contraseña:", txtConfirmar,
                "Rol:", cbRol
            };

            int resp = JOptionPane.showConfirmDialog(
                this, formulario, "Nuevo usuario",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );

            if (resp != JOptionPane.OK_OPTION) {
                return;
            }

            String clave = new String(txtClave.getPassword());
            String confirmar = new String(txtConfirmar.getPassword());

            if (!clave.equals(confirmar)) {
                mostrarAviso("Las contraseñas no coinciden");
                return;
            }

            servicio.crear(
                txtNombre.getText(), txtUsuario.getText(), clave,
                (Rol) cbRol.getSelectedItem()
            );

            cargarUsuarios();

        } catch (IllegalArgumentException | SecurityException e) {
            mostrarAviso(e.getMessage());

        } catch (SQLException e) {
            mostrarError("No se pudo crear el usuario: "
                + e.getMessage());
        }
    }

    private void editarUsuario() {

        Usuario usuario = usuarioSeleccionado();

        if (usuario == null) {
            return;
        }

        try {
            List<Rol> roles = servicio.listarRoles();

            JTextField txtNombre =
                new JTextField(usuario.getNombreCompleto());
            JComboBox<Rol> cbRol = new JComboBox<>(
                roles.toArray(new Rol[0])
            );

            for (Rol r : roles) {
                if (r.getId() == usuario.getRol().getId()) {
                    cbRol.setSelectedItem(r);
                }
            }

            Object[] formulario = {
                "Usuario: " + usuario.getNombreUsuario(),
                "Nombre completo:", txtNombre,
                "Rol:", cbRol
            };

            int resp = JOptionPane.showConfirmDialog(
                this, formulario, "Editar usuario",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );

            if (resp != JOptionPane.OK_OPTION) {
                return;
            }

            servicio.actualizar(
                usuario, txtNombre.getText(),
                (Rol) cbRol.getSelectedItem()
            );

            cargarUsuarios();

        } catch (IllegalArgumentException | SecurityException e) {
            mostrarAviso(e.getMessage());

        } catch (SQLException e) {
            mostrarError("No se pudo modificar el usuario: "
                + e.getMessage());
        }
    }

    private void cambiarContrasena() {

        Usuario usuario = usuarioSeleccionado();

        if (usuario == null) {
            return;
        }

        JPasswordField txtClave = new JPasswordField();
        JPasswordField txtConfirmar = new JPasswordField();

        Object[] formulario = {
            "Nueva contraseña para " + usuario.getNombreUsuario()
                + " (mín. 6, letras y números):", txtClave,
            "Confirmar contraseña:", txtConfirmar
        };

        int resp = JOptionPane.showConfirmDialog(
            this, formulario, "Cambiar contraseña",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (resp != JOptionPane.OK_OPTION) {
            return;
        }

        char[] clave = txtClave.getPassword();
        char[] confirmar = txtConfirmar.getPassword();

        try {
            if (!Arrays.equals(clave, confirmar)) {
                mostrarAviso("Las contraseñas no coinciden");
                return;
            }

            servicio.cambiarContrasena(usuario, new String(clave));

            JOptionPane.showMessageDialog(
                this, "Contraseña actualizada", "Listo",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IllegalArgumentException | SecurityException e) {
            mostrarAviso(e.getMessage());

        } catch (SQLException e) {
            mostrarError("No se pudo cambiar la contraseña: "
                + e.getMessage());

        } finally {
            Arrays.fill(clave, '\0');
            Arrays.fill(confirmar, '\0');
        }
    }

    private void cambiarEstado() {

        Usuario usuario = usuarioSeleccionado();

        if (usuario == null) {
            return;
        }

        boolean nuevoEstado = !usuario.isActivo();

        int resp = JOptionPane.showConfirmDialog(
            this,
            (nuevoEstado ? "¿Reactivar" : "¿Dar de baja")
                + " al usuario \"" + usuario.getNombreUsuario() + "\"?",
            "Confirmar", JOptionPane.YES_NO_OPTION
        );

        if (resp != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            servicio.cambiarEstado(usuario, nuevoEstado);
            cargarUsuarios();

        } catch (IllegalArgumentException | SecurityException e) {
            mostrarAviso(e.getMessage());

        } catch (SQLException e) {
            mostrarError("No se pudo cambiar el estado: "
                + e.getMessage());
        }
    }

    // ------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------

    private Usuario usuarioSeleccionado() {

        int fila = tabla.getSelectedRow();

        if (fila < 0 || fila >= usuarios.size()) {
            mostrarAviso("Selecciona un usuario de la tabla");
            return null;
        }

        return usuarios.get(tabla.convertRowIndexToModel(fila));
    }

    private void actualizarBotones() {

        int fila = tabla.getSelectedRow();
        boolean haySeleccion = fila >= 0 && fila < usuarios.size();

        btnEditar.setEnabled(haySeleccion);
        btnContrasena.setEnabled(haySeleccion);
        btnEstado.setEnabled(haySeleccion);

        btnEstado.setText(
            haySeleccion && !usuarios.get(fila).isActivo()
                ? "Reactivar" : "Dar de baja"
        );
    }

    private JButton crearBoton(String texto, Color color) {

        JButton boton = new JButton(texto);
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Arial", Font.BOLD, 12));
        boton.setFocusPainted(false);
        boton.setPreferredSize(new Dimension(160, 32));
        return boton;
    }

    private void mostrarAviso(String mensaje) {
        JOptionPane.showMessageDialog(
            this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE
        );
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
            this, mensaje, "Error", JOptionPane.ERROR_MESSAGE
        );
    }
}
