package com.superpollo.vista;

import com.superpollo.modelo.Combo;
import com.superpollo.servicio.ComboService;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Formulario completo para editar un combo (nombre, descripcion,
 * precio, vigencia y productos). Tambien sirve para crear uno nuevo.
 */
public class DialogoCombo extends JDialog {

    private static final Color VERDE = new Color(54, 143, 77);
    private static final Color NARANJA = new Color(244, 119, 32);

    private final ComboService servicio = new ComboService();
    private final Combo combo;          // null = combo nuevo
    private final PanelProductosCombo panelProductos;

    private JTextField txtNombre;
    private JTextField txtDescripcion;
    private JTextField txtPrecio;
    private JTextField txtInicio;
    private JTextField txtFin;

    private boolean guardado = false;

    public DialogoCombo(Frame padre, Combo combo) {

        super(padre, combo == null ? "Nuevo combo" : "Editar combo", true);

        this.combo = combo;
        this.panelProductos = new PanelProductosCombo(
            servicio,
            combo == null ? List.of() : combo.getDetalles()
        );

        setSize(620, 640);
        setLocationRelativeTo(padre);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(crearFormulario(), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(0, 15, 0, 15),
            BorderFactory.createTitledBorder("Productos incluidos *")
        ));
        centro.add(panelProductos, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        add(crearBotones(), BorderLayout.SOUTH);

        if (combo != null) {
            cargarDatos(combo);
        }
    }

    public boolean seGuardo() {
        return guardado;
    }

    private JPanel crearFormulario() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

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

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panel.add(btnCancelar);
        panel.add(btnGuardar);

        getRootPane().setDefaultButton(btnGuardar);

        return panel;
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
            nuevo.setDetalles(panelProductos.getDetalles());

            if (combo == null) {
                servicio.registrar(nuevo);
            } else {
                servicio.actualizar(nuevo);
            }

            guardado = true;
            dispose();

        } catch (IllegalArgumentException | SecurityException e) {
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
            throw new IllegalArgumentException("El precio es obligatorio");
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
