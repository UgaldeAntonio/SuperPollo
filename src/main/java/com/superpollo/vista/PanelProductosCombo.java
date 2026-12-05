package com.superpollo.vista;

import com.superpollo.modelo.ComboDetalle;
import com.superpollo.modelo.ProductoBasico;
import com.superpollo.servicio.ComboService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel para armar la composicion de un combo: elegir producto y
 * cantidad, agregarlos a una lista y quitarlos.
 * Lo usan DialogoCombo (editar) y DialogoProductos (alta rapida).
 */
public class PanelProductosCombo extends JPanel {

    private static final Color VERDE = new Color(54, 143, 77);

    private final List<ComboDetalle> detalles = new ArrayList<>();

    private JComboBox<ProductoBasico> cbProducto;
    private JSpinner spCantidad;
    private DefaultTableModel modeloDetalles;
    private JTable tablaDetalles;

    public PanelProductosCombo(ComboService servicio,
                               List<ComboDetalle> iniciales) {

        super(new BorderLayout(8, 8));

        crearInterfaz();
        cargarProductos(servicio);

        for (ComboDetalle d : iniciales) {
            detalles.add(new ComboDetalle(
                d.getIdProducto(), d.getNombreProducto(),
                d.getCantidad()
            ));
        }

        refrescarTabla();
    }

    public List<ComboDetalle> getDetalles() {
        return new ArrayList<>(detalles);
    }

    private void crearInterfaz() {

        cbProducto = new JComboBox<>();
        spCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));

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

        add(selector, BorderLayout.NORTH);
        add(new JScrollPane(tablaDetalles), BorderLayout.CENTER);
        add(abajo, BorderLayout.SOUTH);
    }

    private void cargarProductos(ComboService servicio) {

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

    private void agregarProducto() {

        ProductoBasico producto =
            (ProductoBasico) cbProducto.getSelectedItem();

        if (producto == null) {
            aviso("No hay productos activos disponibles");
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
            aviso("Selecciona el producto que quieres quitar");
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

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(
            this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE
        );
    }
}
