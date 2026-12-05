package com.superpollo.vista;

import com.superpollo.configuracion.ConfiguracionCaja;
import com.superpollo.modelo.Combo;
import com.superpollo.modelo.ComboDetalle;
import com.superpollo.modelo.Permiso;
import com.superpollo.servicio.ComboService;
import com.superpollo.servicio.Sesion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * HU-09 - Combos y promociones (solo Administrador).
 * Distribucion segun el maquetado:
 *   arriba: Nombre del combo | Productos incluidos | Precio | [+]
 *   centro: tabla ID, Combo/Promocion, Contenido, Precio, Estado
 *   abajo:  Editar Combo | Desactivar | Activar en Caja
 *
 * CA1: registrar combos con sus precios.
 * CA2: modificar las promociones existentes.
 * CA3: activar un combo para que se pueda elegir durante una venta.
 */
public class VentanaCombos extends JFrame {

    private static final Color AZUL = new Color(131, 200, 235);
    private static final Color GRIS = new Color(230, 230, 230);
    private static final Color VERDE = new Color(54, 143, 77);
    private static final Color VERDE_MAS = new Color(0, 184, 90);
    private static final Color NARANJA = new Color(244, 119, 32);
    private static final Color MORADO = new Color(120, 75, 176);

    private JTextField txtNombre;
    private JTextField txtProductos;
    private JTextField txtPrecio;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JButton btnEditar;
    private JButton btnDesactivar;
    private JButton btnActivar;

    private final ComboService servicio = new ComboService();
    private List<Combo> combos = new ArrayList<>();

    // Composicion elegida en el formulario rapido
    private List<ComboDetalle> detallesFormulario = new ArrayList<>();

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

    // ------------------------------------------------------------
    // Interfaz
    // ------------------------------------------------------------

    private void crearEncabezado() {

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(AZUL);
        encabezado.setPreferredSize(new Dimension(0, 65));
        encabezado.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        JLabel sucursal = new JLabel(
            "<html>Tolcayuca Hidalgo<br>Combos #"
            + ConfiguracionCaja.idCaja() + "</html>"
        );
        sucursal.setFont(new Font("Arial", Font.BOLD, 12));
        sucursal.setPreferredSize(new Dimension(180, 0));

        JLabel titulo = new JLabel(
            "Pollería \"Super pollos\"", SwingConstants.CENTER
        );
        titulo.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel usuario = new JLabel(
            "<html><div style='text-align:right'>"
            + Sesion.getInstancia().getUsuario().getEtiquetaEncabezado()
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
        menu.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 3, MORADO));

        JButton btnCombos = crearBotonMenu("Combos");
        JButton btnNuevo = crearBotonMenu("Nuevo");
        JButton btnSalir = crearBotonMenu("Salir");

        btnCombos.addActionListener(e -> cargarCombos());
        btnNuevo.addActionListener(e -> limpiarFormulario());
        btnSalir.addActionListener(e -> dispose());

        menu.add(Box.createVerticalStrut(15));
        menu.add(btnCombos);
        menu.add(Box.createVerticalStrut(10));
        menu.add(btnNuevo);
        menu.add(Box.createVerticalGlue());
        menu.add(btnSalir);
        menu.add(Box.createVerticalStrut(15));

        add(menu, BorderLayout.WEST);
    }

    private void crearContenido() {

        JPanel contenido = new JPanel(new BorderLayout(10, 10));
        contenido.setBackground(GRIS);
        contenido.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        contenido.add(crearFormularioRapido(), BorderLayout.NORTH);
        contenido.add(crearTabla(), BorderLayout.CENTER);
        contenido.add(crearBotones(), BorderLayout.SOUTH);

        add(contenido, BorderLayout.CENTER);
        actualizarBotones();
    }

    // Fila superior del maquetado: Nombre | Productos | Precio | [+]
    private JPanel crearFormularioRapido() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        txtNombre = new JTextField();
        txtProductos = new JTextField();
        txtProductos.setEditable(false);
        txtProductos.setBackground(Color.WHITE);
        txtProductos.setCursor(new Cursor(Cursor.HAND_CURSOR));
        txtProductos.setToolTipText("Haz clic para elegir los productos");
        txtPrecio = new JTextField();

        txtProductos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                elegirProductos();
            }
        });

        JButton btnMas = new JButton("+");
        btnMas.setFont(new Font("Arial", Font.BOLD, 26));
        btnMas.setBackground(VERDE_MAS);
        btnMas.setForeground(Color.WHITE);
        btnMas.setFocusPainted(false);
        btnMas.setPreferredSize(new Dimension(52, 40));
        btnMas.setToolTipText("Registrar combo");
        btnMas.addActionListener(e -> registrarDesdeFormulario());

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 3, 12);
        c.anchor = GridBagConstraints.WEST;

        c.gridy = 0;
        c.gridx = 0; c.weightx = 0.35;
        panel.add(etiqueta("Nombre del Combo"), c);
        c.gridx = 1; c.weightx = 0.45;
        panel.add(etiqueta("Productos Incluidos"), c);
        c.gridx = 2; c.weightx = 0.15;
        panel.add(etiqueta("Precio"), c);

        c.gridy = 1;
        c.insets = new Insets(0, 0, 0, 12);
        c.gridx = 0; c.weightx = 0.35;
        panel.add(txtNombre, c);
        c.gridx = 1; c.weightx = 0.45;
        panel.add(txtProductos, c);
        c.gridx = 2; c.weightx = 0.15;
        panel.add(txtPrecio, c);
        c.gridx = 3; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        c.insets = new Insets(0, 0, 0, 0);
        panel.add(btnMas, c);

        for (JTextField campo : new JTextField[]{
                txtNombre, txtProductos, txtPrecio}) {
            campo.setPreferredSize(new Dimension(150, 34));
        }

        return panel;
    }

    private JScrollPane crearTabla() {

        modeloTabla = new DefaultTableModel(
            new Object[]{
                "ID", "Combo / Promoción", "Contenido", "Precio", "Estado"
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

        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editarCombo();
                }
            }
        });

        return new JScrollPane(tabla);
    }

    private JPanel crearBotones() {

        JButton btnEditarCombo = crearBoton("Editar Combo", Color.GRAY);
        JButton btnDesactivarCombo = crearBoton("Desactivar", NARANJA);
        JButton btnActivarCombo = crearBoton("Activar en Caja", VERDE);

        btnEditar = btnEditarCombo;
        btnDesactivar = btnDesactivarCombo;
        btnActivar = btnActivarCombo;

        btnEditar.addActionListener(e -> editarCombo());
        btnDesactivar.addActionListener(e -> cambiarEstado(false));
        btnActivar.addActionListener(e -> cambiarEstado(true));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        botones.setOpaque(false);
        botones.add(btnEditar);
        botones.add(btnDesactivar);
        botones.add(btnActivar);

        return botones;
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
                String.format("%03d", combo.getId()),
                combo.getNombre(),
                combo.getContenido(),
                String.format(Locale.US, "$%,.2f", combo.getPrecio()),
                textoEstado(combo, hoy)
            });
        }

        actualizarBotones();
    }

    private void elegirProductos() {

        DialogoProductos dialogo =
            new DialogoProductos(this, servicio, detallesFormulario);
        dialogo.setVisible(true);

        detallesFormulario = new ArrayList<>(dialogo.getResultado());

        txtProductos.setText(detallesFormulario.stream()
            .map(ComboDetalle::toString)
            .collect(Collectors.joining(", ")));
    }

    private void registrarDesdeFormulario() {

        try {
            Combo combo = new Combo();
            combo.setNombre(txtNombre.getText());
            combo.setPrecio(leerPrecio(txtPrecio.getText()));
            combo.setDetalles(detallesFormulario);

            servicio.registrar(combo);

            limpiarFormulario();
            cargarCombos();

        } catch (IllegalArgumentException | SecurityException e) {
            mostrarAviso(e.getMessage());

        } catch (SQLException e) {
            mostrarError("No se pudo registrar el combo: "
                + e.getMessage());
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

    private void cambiarEstado(boolean activar) {

        Combo combo = comboSeleccionado();

        if (combo == null) {
            mostrarAviso("Selecciona un combo de la tabla");
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(
            this,
            (activar ? "¿Activar en caja" : "¿Desactivar")
                + " el combo \"" + combo.getNombre() + "\"?",
            "Confirmar", JOptionPane.YES_NO_OPTION
        );

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            servicio.cambiarEstado(combo, activar);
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

    private void limpiarFormulario() {

        txtNombre.setText("");
        txtProductos.setText("");
        txtPrecio.setText("");
        detallesFormulario = new ArrayList<>();
        txtNombre.requestFocusInWindow();
    }

    private BigDecimal leerPrecio(String texto) {

        String limpio = texto.replace("$", "").replace(",", "").trim();

        if (limpio.isEmpty()) {
            throw new IllegalArgumentException("El precio es obligatorio");
        }

        try {
            return new BigDecimal(limpio);

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "El precio no es un número válido"
            );
        }
    }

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
        btnDesactivar.setEnabled(combo != null && combo.isActivo());
        btnActivar.setEnabled(combo != null && !combo.isActivo());
    }

    private String textoEstado(Combo combo, LocalDate hoy) {

        if (!combo.isActivo()) {
            return "Inactivo";
        }

        return combo.estaVigente(hoy) ? "Activo" : "Fuera de vigencia";
    }

    private JLabel etiqueta(String texto) {

        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font("Arial", Font.BOLD, 14));
        return etiqueta;
    }

    private JButton crearBoton(String texto, Color color) {

        JButton boton = new JButton(texto);
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Arial", Font.BOLD, 12));
        boton.setFocusPainted(false);
        boton.setPreferredSize(new Dimension(140, 32));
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
