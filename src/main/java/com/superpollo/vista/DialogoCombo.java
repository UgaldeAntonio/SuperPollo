package com.superpollo.vista;

import com.superpollo.modelo.Combo;
import com.superpollo.modelo.ComboDetalle;
import com.superpollo.modelo.ProductoBasico;
import com.superpollo.servicio.ComboService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Formulario para registrar un combo nuevo o editar uno existente.
 */
public class DialogoCombo extends JDialog {

    private static final Color VERDE = new Color(54, 143, 77);
    private static final Color NARANJA = new Color(244, 119, 32);

    private final ComboService servicio = new ComboService();
    private final Combo combo;          // null = combo nuevo
    private final List<ComboDetalle> detalles = new ArrayList<>();

    private JTextField txtNombre;
    private JTextField txtDescripcion;
    private JTextField txtPrecio;
    private JTextField txtInicio;
    private JTextField txtFin;
    private JComboBox<ProductoBasico> cbProducto;
    private JSpinner spCantidad;
    private DefaultTableModel modeloDetalles;
    private JTable tablaDetalles;

    private boolean guardado = false;

    public DialogoCombo(Frame padre, Combo combo) {

        super(padre, combo == null ? "Nuevo combo" : "Editar combo", true);

        this.combo = combo;

        setSize(620, 640);
        setLocationRelativeTo(padre);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(crearFormulario(), BorderLayout.NORTH);
        add(crearPanelProductos(), BorderLayout.CENTER);
        add(crearBotones(), BorderLayout.SOUTH);

        cargarProductos();

        if (combo != null) {
            cargarDatos(combo);
        }
    }

    public boolean seGuardo() {
        return guardado;
    }

    private JPanel crearFormulario() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 5, 15)
        );

        txtNombre = new JTextField();
        txtDescripcion = new JTextField();
        txtPrecio = new JTextField();
        txtInicio = new JTextField();
        txtFin = new JTextField();

        agregarFila(panel, 0, "Nombre del combo *", txtNombre);
        agregarFila(panel, 1, "Descripción", txtDescripcion);
        agregarFila(panel, 2, "Precio ($) *", txtPrecio);
        agregarFila(panel, 3, "Vigente desde (AAAA-MM-DD)", txtInicio);
        agregarFila(panel, 4, "Vigente hasta (AAAA-MM-DD)", txtFin);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 5;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(4, 0, 0, 0);

        JLabel nota = new JLabel(
            "Las fechas son opcionales; sin fechas el combo es permanente."
        );
        nota.setFont(new Font("Arial", Font.ITALIC, 11));
        nota.setForeground(Color.GRAY);
        panel.add(nota, c);

        return panel;
    }

    private void agregarFila(JPanel panel, int fila, String texto,
                             JComponent campo) {

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = fila;
        c.insets = new Insets(4, 0, 4, 10);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        panel.add(new JLabel(texto), c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);
        panel.add(campo, c);
    }

    private JPanel crearPanelProductos() {

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(0, 15, 0, 15),
            BorderFactory.createTitledBorder("Productos incluidos *")
        ));

        cbProducto = new JComboBox<>();
        spCantidad = new JSpinner(
            new SpinnerNumberModel(1, 1, 99, 1)
        );

        JButton btnAgregar = new JButton("Agregar");
        btnAgregar.setBackground(VERDE);
        btnAgregar.setForeground(Color.WHITE);
        btnAgregar.setFocusPainted(false);
        btnAgregar.addActionListener(e -> agregarProducto());

        JPanel selector = new JPanel(new BorderLayout(8, 0));
        selector.add(cbProducto, BorderLayout.CENTER);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        derecha.add(new JLabel("Cantidad"));
        derecha.add(spCantidad);
        derecha.add(btnAgregar);
        selector.add(derecha, BorderLayout.EAST);

        modeloDetalles = new DefaultTableModel(
            new Object[]{"Cantidad", "Producto"}, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaDetalles = new JTable(modeloDetalles);
        tablaDetalles.setRowHeight(24);
        tablaDetalles.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );
        tablaDetalles.getColumnModel().getColumn(0).setMaxWidth(90);

        JButton btnQuitar = new JButton("Quitar seleccionado");
        btnQuitar.setBackground(Color.GRAY);
        btnQuitar.setForeground(Color.WHITE);
        btnQuitar.setFocusPainted(false);
        btnQuitar.addActionListener(e -> quitarProducto());

        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        abajo.add(btnQuitar);

        panel.add(selector, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaDetalles), BorderLayout.CENTER);
        panel.add(abajo, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearBotones() {

        JButton btnGuardar = new JButton("Guardar combo");
        btnGuardar.setBackground(VERDE);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("Arial", Font.BOLD, 12));
        btnGuardar.setFocusPainted(false);
        btnGuardar.addActionListener(e -> guardar());

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setBackground(NARANJA);
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setFont(new Font("Arial", Font.BOLD, 12));
        btnCancelar.setFocusPainted(false);
        btnCancelar.addActionListener(e -> dispose());

        JPanel panel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 10)
        );
        panel.add(btnCancelar);
        panel.add(btnGuardar);

        getRootPane().setDefaultButton(btnGuardar);

        return panel;
    }

    // ------------------------------------------------------------
    // Logica del formulario
    // ------------------------------------------------------------

    private void cargarProductos() {

        try {
            for (ProductoBasico p : servicio.listarProductos()) {
                cbProducto.addItem(p);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this, "No se pudieron cargar los productos: "
                    + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void cargarDatos(Combo combo) {

        txtNombre.setText(combo.getNombre());
        txtDescripcion.setText(
            combo.getDescripcion() == null ? "" : combo.getDescripcion()
        );
        txtPrecio.setText(combo.getPrecio().toPlainString());

        txtInicio.setText(combo.getFechaInicio() == null
            ? "" : combo.getFechaInicio().toString());
        txtFin.setText(combo.getFechaFin() == null
            ? "" : combo.getFechaFin().toString());

        for (ComboDetalle d : combo.getDetalles()) {
            detalles.add(new ComboDetalle(
                d.getIdProducto(), d.getNombreProducto(),
                d.getCantidad()
            ));
        }

        refrescarTabla();
    }

    private void agregarProducto() {

        ProductoBasico producto =
            (ProductoBasico) cbProducto.getSelectedItem();

        if (producto == null) {
            mostrarAviso("No hay productos activos disponibles");
            return;
        }

        int cantidad = (Integer) spCantidad.getValue();

        // Si el producto ya esta en el combo, se suma la cantidad
        for (ComboDetalle d : detalles) {
            if (d.getIdProducto() == producto.id()) {
                d.setCantidad(d.getCantidad() + cantidad);
                refrescarTabla();
                return;
            }
        }

        detalles.add(new ComboDetalle(
            producto.id(), producto.nombre(), cantidad
        ));

        refrescarTabla();
    }

    private void quitarProducto() {

        int fila = tablaDetalles.getSelectedRow();

        if (fila < 0) {
            mostrarAviso("Selecciona el producto que quieres quitar");
            return;
        }

        detalles.remove(fila);
        refrescarTabla();
    }

    private void refrescarTabla() {

        modeloDetalles.setRowCount(0);

        for (ComboDetalle d : detalles) {
            modeloDetalles.addRow(new Object[]{
                d.getCantidad(), d.getNombreProducto()
            });
        }
    }

    private void guardar() {

        Combo nuevo = new Combo();

        try {
            nuevo.setId(combo == null ? 0 : combo.getId());
            nuevo.setActivo(combo == null || combo.isActivo());
            nuevo.setNombre(txtNombre.getText());

            String descripcion = txtDescripcion.getText().trim();
            nuevo.setDescripcion(
                descripcion.isEmpty() ? null : descripcion
            );

            nuevo.setPrecio(leerPrecio());
            nuevo.setFechaInicio(leerFecha(txtInicio, "de inicio"));
            nuevo.setFechaFin(leerFecha(txtFin, "de fin"));
            nuevo.setDetalles(detalles);

            if (combo == null) {
                servicio.registrar(nuevo);
            } else {
                servicio.actualizar(nuevo);
            }

            guardado = true;
            dispose();

        } catch (IllegalArgumentException e) {
            mostrarAviso(e.getMessage());

        } catch (SecurityException e) {
            mostrarAviso(e.getMessage());

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this, "No se pudo guardar el combo:\n" + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private BigDecimal leerPrecio() {

        String texto = txtPrecio.getText()
            .replace("$", "").replace(",", "").trim();

        if (texto.isEmpty()) {
            throw new IllegalArgumentException(
                "El precio es obligatorio"
            );
        }

        try {
            return new BigDecimal(texto);

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "El precio no es un número válido"
            );
        }
    }

    private LocalDate leerFecha(JTextField campo, String nombre) {

        String texto = campo.getText().trim();

        if (texto.isEmpty()) {
            return null;
        }

        try {
            return LocalDate.parse(texto);

        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                "La fecha " + nombre
                + " no es válida. Usa el formato AAAA-MM-DD"
            );
        }
    }

    private void mostrarAviso(String mensaje) {
        JOptionPane.showMessageDialog(
            this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE
        );
    }
}
