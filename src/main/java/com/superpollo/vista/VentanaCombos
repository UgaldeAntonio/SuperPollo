package com.superpollo.vista;

import com.superpollo.modelo.Combo;
import com.superpollo.modelo.Permiso;
import com.superpollo.servicio.ComboService;
import com.superpollo.servicio.Sesion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * HU-09 - Combos y promociones (solo Administrador).
 *
 * CA1: registrar combos con sus precios.
 * CA2: modificar las promociones existentes.
 * CA3: los combos activos y vigentes aparecen en la pantalla de ventas.
 */
public class VentanaCombos extends JFrame {

    private static final Color AZUL = new Color(131, 200, 235);
    private static final Color GRIS = new Color(230, 230, 230);
    private static final Color VERDE = new Color(54, 143, 77);
    private static final Color NARANJA = new Color(244, 119, 32);
    private static final Color MORADO = new Color(120, 75, 176);

    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JButton btnNuevo;
    private JButton btnEditar;
    private JButton btnEstado;

    private final ComboService servicio = new ComboService();
    private List<Combo> combos = new ArrayList<>();

    public VentanaCombos() {

        // Si no es administrador, la ventana ni se crea
        Sesion.getInstancia().exigirPermiso(Permiso.ADMINISTRAR_COMBOS);

        setTitle("SuperPollo - Combos y promociones");
        setSize(1000, 600);
        setMinimumSize(new Dimension(850, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        crearEncabezado();
        crearMenuLateral();
        crearContenido();
        cargarCombos();
    }

    private void crearEncabezado() {

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(AZUL);
        encabezado.setPreferredSize(new Dimension(0, 65));
        encabezado.setBorder(
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        );

        JLabel sucursal = new JLabel(
            "<html>Tolcayuca Hidalgo<br>Combos #1</html>"
        );
        sucursal.setFont(new Font("Arial", Font.BOLD, 12));
        sucursal.setPreferredSize(new Dimension(180, 0));

        JLabel titulo = new JLabel(
            "Pollería \"Super pollos\"", SwingConstants.CENTER
        );
        titulo.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel usuario = new JLabel(
            "<html>Administrador<br>Modo Local</html>"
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

        JButton btnNuevoMenu = crearBotonMenu("Nuevo");
        JButton btnSalir = crearBotonMenu("Salir");

        btnNuevoMenu.addActionListener(e -> nuevoCombo());
        btnSalir.addActionListener(e -> dispose());

        menu.add(Box.createVerticalStrut(15));
        menu.add(btnNuevoMenu);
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

        JLabel titulo = new JLabel("Combos y promociones");
        titulo.setFont(new Font("Arial", Font.BOLD, 18));

        modeloTabla = new DefaultTableModel(
            new Object[]{
                "ID", "Combo / Promoción", "Contenido",
                "Precio", "Vigencia", "Estado"
            }, 0) {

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
        tabla.getColumnModel().getColumn(2).setPreferredWidth(300);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarBotones();
            }
        });

        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editarCombo();
                }
            }
        });

        btnNuevo = crearBoton("Nuevo combo", VERDE);
        btnEditar = crearBoton("Editar combo", Color.GRAY);
        btnEstado = crearBoton("Desactivar", NARANJA);

        btnNuevo.addActionListener(e -> nuevoCombo());
        btnEditar.addActionListener(e -> editarCombo());
        btnEstado.addActionListener(e -> cambiarEstado());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        botones.setOpaque(false);
        botones.add(btnNuevo);
        botones.add(btnEditar);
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

    private void cargarCombos() {

        try {
            combos = servicio.listar();

        } catch (SQLException e) {
            mostrarError("No se pudieron cargar los combos: "
                + e.getMessage());
            return;
        }

        modeloTabla.setRowCount(0);
        LocalDate hoy = LocalDate.now();

        for (Combo combo : combos) {

            modeloTabla.addRow(new Object[]{
                combo.getId(),
                combo.getNombre(),
                combo.getContenido(),
                String.format(Locale.US, "$%,.2f", combo.getPrecio()),
                textoVigencia(combo),
                textoEstado(combo, hoy)
            });
        }

        actualizarBotones();
    }

    private void nuevoCombo() {

        DialogoCombo dialogo = new DialogoCombo(this, null);
        dialogo.setVisible(true);

        if (dialogo.seGuardo()) {
            cargarCombos();
        }
    }

    private void editarCombo() {

        Combo combo = comboSeleccionado();

        if (combo == null) {
            mostrarAviso("Selecciona un combo de la tabla");
            return;
        }

        DialogoCombo dialogo = new DialogoCombo(this, combo);
        dialogo.setVisible(true);

        if (dialogo.seGuardo()) {
            cargarCombos();
        }
    }

    private void cambiarEstado() {

        Combo combo = comboSeleccionado();

        if (combo == null) {
            mostrarAviso("Selecciona un combo de la tabla");
            return;
        }

        boolean nuevoEstado = !combo.isActivo();

        int respuesta = JOptionPane.showConfirmDialog(
            this,
            (nuevoEstado ? "¿Activar" : "¿Desactivar")
                + " el combo \"" + combo.getNombre() + "\"?",
            "Confirmar", JOptionPane.YES_NO_OPTION
        );

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            servicio.cambiarEstado(combo, nuevoEstado);
            cargarCombos();

        } catch (SQLException e) {
            mostrarError("No se pudo cambiar el estado: "
                + e.getMessage());

        } catch (SecurityException e) {
            mostrarAviso(e.getMessage());
        }
    }

    // ------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------

    private Combo comboSeleccionado() {

        int fila = tabla.getSelectedRow();

        if (fila < 0 || fila >= combos.size()) {
            return null;
        }

        return combos.get(tabla.convertRowIndexToModel(fila));
    }

    private void actualizarBotones() {

        Combo combo = comboSeleccionado();

        btnEditar.setEnabled(combo != null);
        btnEstado.setEnabled(combo != null);

        btnEstado.setText(
            combo != null && !combo.isActivo()
                ? "Activar en caja" : "Desactivar"
        );
    }

    private String textoVigencia(Combo combo) {

        if (combo.getFechaInicio() == null
                && combo.getFechaFin() == null) {
            return "Permanente";
        }

        String inicio = combo.getFechaInicio() == null
            ? "..." : combo.getFechaInicio().toString();

        String fin = combo.getFechaFin() == null
            ? "..." : combo.getFechaFin().toString();

        return inicio + " a " + fin;
    }

    private String textoEstado(Combo combo, LocalDate hoy) {

        if (!combo.isActivo()) {
            return "Inactivo";
        }

        return combo.estaVigente(hoy) ? "Activo" : "Fuera de vigencia";
    }

    private JButton crearBoton(String texto, Color color) {

        JButton boton = new JButton(texto);
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Arial", Font.BOLD, 12));
        boton.setFocusPainted(false);
        boton.setPreferredSize(new Dimension(130, 32));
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
