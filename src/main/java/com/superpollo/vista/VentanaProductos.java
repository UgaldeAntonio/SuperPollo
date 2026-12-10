
package com.superpollo.vista;

import com.superpollo.modelo.Categoria;
import com.superpollo.modelo.Producto;
import com.superpollo.repositorio.CategoriaRepository;
import com.superpollo.repositorio.ProductoRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import com.superpollo.modelo.Permiso;
import com.superpollo.servicio.Sesion;

public class VentanaProductos extends JFrame {

    private final CategoriaRepository categoriaRepository =
            new CategoriaRepository();

    private final ProductoRepository productoRepository =
            new ProductoRepository();

    private JComboBox<Categoria> cbCategoria;
    private JTextField txtCodigo;
    private JTextField txtNombre;
    private JTextField txtDescripcion;
    private JTextField txtPrecio;
    private JTextField txtBuscar;
    private JPanel panelContenido;

    private JTable tabla;
    private DefaultTableModel modelo;

    private static final Color AZUL =
            new Color(131, 200, 235);

    private static final Color GRIS =
            new Color(230, 230, 230);

    private static final Color VERDE =
            new Color(54, 143, 77);

    public VentanaProductos() {
        Sesion.getInstancia().exigirPermiso(
        Permiso.CONSULTAR_PRODUCTOS);

        setTitle("SuperPollo - Administración de productos");
        setSize(1050, 650);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        crearEncabezado();

        panelContenido = new JPanel(new BorderLayout(10, 10));
        add(panelContenido, BorderLayout.CENTER);

        crearFormulario();
        crearTabla();
        crearBotones();
        boolean puedeEditar = Sesion.getInstancia()
        .tienePermiso(Permiso.ADMINISTRAR_PRODUCTOS);

        cbCategoria.setEnabled(puedeEditar);
        txtCodigo.setEditable(puedeEditar);
        txtNombre.setEditable(puedeEditar);
        txtDescripcion.setEditable(puedeEditar);
        txtPrecio.setEditable(puedeEditar);

        cargarCategorias();
        cargarProductos();
    }

    private void crearEncabezado() {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(AZUL);
        panel.setPreferredSize(new Dimension(0, 65));

        JLabel titulo = new JLabel(
                "Administración de productos",
                SwingConstants.CENTER
        );

        titulo.setFont(new Font("Arial", Font.BOLD, 23));

        panel.add(titulo, BorderLayout.CENTER);

        add(panel, BorderLayout.NORTH);
    }

    private void crearFormulario() {

    JPanel formulario = new JPanel(
            new GridLayout(3, 4, 10, 10)
    );

    formulario.setBackground(GRIS);
    formulario.setPreferredSize(new Dimension(0, 155));

    formulario.setBorder(
            BorderFactory.createTitledBorder(
                    "Información del producto"
            )
    );

    cbCategoria = new JComboBox<>();

    txtCodigo = new JTextField();
    txtNombre = new JTextField();
    txtDescripcion = new JTextField();
    txtPrecio = new JTextField();

    formulario.add(new JLabel("Categoría:"));
    formulario.add(cbCategoria);

    formulario.add(new JLabel("Código de barras:"));
    formulario.add(txtCodigo);

    formulario.add(new JLabel("Nombre:"));
    formulario.add(txtNombre);

    formulario.add(new JLabel("Descripción:"));
    formulario.add(txtDescripcion);

    formulario.add(new JLabel("Precio ($):"));
    formulario.add(txtPrecio);

    formulario.add(new JLabel(""));
    formulario.add(new JLabel(""));

    panelContenido.add(formulario, BorderLayout.NORTH);
}

    private void crearTabla() {

        String[] columnas = {
                "ID",
                "Categoría",
                "Código",
                "Producto",
                "Descripción",
                "Precio",
                "Activo"
        };

        modelo = new DefaultTableModel(columnas, 0) {

            @Override
            public boolean isCellEditable(
                    int fila, int columna) {
                return false;
            }
        };


        tabla = new JTable(modelo);

        configurarColumnaCategoria();

        tabla.setRowHeight(28);

        tabla.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );


        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarProducto();
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);

        JPanel panel = new JPanel(new BorderLayout(8, 8));

        txtBuscar = new JTextField();

        JButton btnBuscar = new JButton("Buscar");
        JButton btnMostrar = new JButton("Mostrar todos");

        btnBuscar.addActionListener(e -> buscarProductos());

        btnMostrar.addActionListener(e -> cargarProductos());

        JPanel busqueda = new JPanel(new BorderLayout(8, 5));

        busqueda.add(
                new JLabel("Buscar producto:"),
                BorderLayout.WEST
        );

        busqueda.add(txtBuscar, BorderLayout.CENTER);

        JPanel accionesBusqueda = new JPanel();

        accionesBusqueda.add(btnBuscar);
        accionesBusqueda.add(btnMostrar);

        busqueda.add(accionesBusqueda, BorderLayout.EAST);

        panel.add(busqueda, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        panelContenido.add(panel, BorderLayout.CENTER);
    }

private void configurarColumnaCategoria() {

    tabla.getColumnModel()
            .getColumn(1)
            .setCellRenderer(new DefaultTableCellRenderer() {

                @Override
                protected void setValue(Object valor) {

                    if (valor instanceof Number numero) {

                        int idCategoria = numero.intValue();

                        for (int i = 0;
                             i < cbCategoria.getItemCount();
                             i++) {

                            Categoria categoria =
                                    cbCategoria.getItemAt(i);

                            if (categoria.getIdCategoria()
                                    == idCategoria) {

                                super.setValue(
                                        categoria.getNombre()
                                );

                                return;
                            }
                        }

                        super.setValue("Categoría " + idCategoria);

                    } else {

                        super.setValue(valor);
                    }
                }
            });
}


    private void crearBotones() {

        JPanel botones = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 10)
        );

        JButton btnGuardar = new JButton("Guardar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnDesactivar = new JButton("Desactivar");
        JButton btnLimpiar = new JButton("Limpiar");

        boolean puedeEditar = Sesion.getInstancia()
                .tienePermiso(Permiso.ADMINISTRAR_PRODUCTOS);

        btnGuardar.setEnabled(puedeEditar);
        btnActualizar.setEnabled(puedeEditar);
        btnDesactivar.setEnabled(puedeEditar);
        btnGuardar.setBackground(VERDE);
        btnGuardar.setForeground(Color.WHITE);

        btnGuardar.addActionListener(
                e -> guardarProducto()
        );

        btnActualizar.addActionListener(
                e -> actualizarProducto()
        );

        btnDesactivar.addActionListener(
                e -> desactivarProducto()
        );

        btnLimpiar.addActionListener(
                e -> limpiarFormulario()
        );

        botones.add(btnGuardar);
        botones.add(btnActualizar);
        botones.add(btnDesactivar);
        botones.add(btnLimpiar);

        add(botones, BorderLayout.PAGE_END);
    }

    private void cargarCategorias() {

        try {

            cbCategoria.removeAllItems();

            List<Categoria> categorias =
                    categoriaRepository.listarActivas();

            for (Categoria categoria : categorias) {
                cbCategoria.addItem(categoria);
            }

            cbCategoria.setRenderer(
                    new DefaultListCellRenderer() {

                @Override
                public Component getListCellRendererComponent(
                        JList<?> lista,
                        Object valor,
                        int indice,
                        boolean seleccionado,
                        boolean enfocado) {

                    super.getListCellRendererComponent(
                            lista, valor, indice,
                            seleccionado, enfocado
                    );

                    if (valor instanceof Categoria categoria) {
                        setText(categoria.getNombre());
                    }

                    return this;
                }
            });

        } catch (SQLException e) {

            mostrarError(
                    "No se pudieron cargar las categorías: "
                            + e.getMessage()
            );
        }
    }

    private void cargarProductos() {

        try {
            mostrarProductos(
                    productoRepository.listarTodos()
            );

        } catch (SQLException e) {

            mostrarError(
                    "No se pudieron cargar los productos: "
                            + e.getMessage()
            );
        }
    }


private void buscarProductos() {

    String criterio = txtBuscar.getText().trim();

    if (criterio.isEmpty()) {
        cargarProductos();
        return;
    }

    try {

        Optional<Producto> producto =
                productoRepository.buscarPorCodigoBarras(criterio);

        if (producto.isPresent()) {

            mostrarProductos(List.of(producto.get()));

        } else {

            mostrarProductos(
                    productoRepository.buscarPorNombre(criterio)
            );
        }

    } catch (SQLException e) {

        mostrarError(
                "Error al buscar: " + e.getMessage()
        );
    }
}

    private void mostrarProductos(List<Producto> productos) {

        modelo.setRowCount(0);

        for (Producto producto : productos) {

            modelo.addRow(new Object[] {
                    producto.getIdProducto(),
                    producto.getIdCategoria(),
                    producto.getCodigoBarras(),
                    producto.getNombre(),
                    producto.getDescripcion(),
                    producto.getPrecioUnitario().toPlainString(),
                    producto.isActivo() ? "Sí" : "No"
            });
        }
    }

    private void guardarProducto() {
        if (!verificarPermisoEdicion()) {
            return;
        }

        Categoria categoria =
                (Categoria) cbCategoria.getSelectedItem();

        if (categoria == null) {
            mostrarError("Selecciona una categoría.");
            return;
        }

        try {

            Producto producto = new Producto(
                    0,
                    categoria.getIdCategoria(),
                    txtCodigo.getText().trim().isEmpty()
                            ? null : txtCodigo.getText().trim(),
                    txtNombre.getText(),
                    txtDescripcion.getText(),
                    new BigDecimal(txtPrecio.getText().trim()),
                    true
            );

            int id = productoRepository.guardar(producto);

            JOptionPane.showMessageDialog(
                    this,
                    "Producto registrado correctamente. ID: " + id
            );

            cargarProductos();
            limpiarFormulario();

        } catch (NumberFormatException e) {

            mostrarError("El precio debe ser numérico.");

        } catch (IllegalArgumentException | SQLException e) {

            mostrarError(e.getMessage());
        }
    }

    private void actualizarProducto() {

        if (!verificarPermisoEdicion()) {
            return;
        }

        int fila = tabla.getSelectedRow();

        if (fila == -1) {
            mostrarError("Selecciona un producto.");
            return;
        }

        Categoria categoria =
                (Categoria) cbCategoria.getSelectedItem();

        if (categoria == null) {
            mostrarError("Selecciona una categoría.");
            return;
        }

        int id = (int) modelo.getValueAt(fila, 0);

        try {

            Optional<Producto> resultado =
                    productoRepository.buscarPorId(id);

            if (resultado.isEmpty()) {
                mostrarError("El producto ya no existe.");
                return;
            }

            Producto producto = resultado.get();

            producto.setIdCategoria(
                    categoria.getIdCategoria()
            );

            producto.setCodigoBarras(
                    txtCodigo.getText().trim().isEmpty()
                            ? null : txtCodigo.getText().trim()
            );

            producto.setNombre(txtNombre.getText());

            producto.setDescripcion(
                    txtDescripcion.getText()
            );

            producto.setPrecioUnitario(
                    new BigDecimal(txtPrecio.getText().trim())
            );

            if (productoRepository.actualizar(producto)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Producto actualizado correctamente."
                );

                cargarProductos();
                limpiarFormulario();
            }

        } catch (NumberFormatException e) {

            mostrarError("El precio debe ser numérico.");

        } catch (IllegalArgumentException | SQLException e) {

            mostrarError(e.getMessage());
        }
    }

    private void desactivarProducto() {
        if (!verificarPermisoEdicion()) {
            return;
        }

        int fila = tabla.getSelectedRow();

        if (fila == -1) {
            mostrarError("Selecciona un producto.");
            return;
        }

        int id = (int) modelo.getValueAt(fila, 0);

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas desactivar este producto?",
                "Confirmar operación",
                JOptionPane.YES_NO_OPTION
        );

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (productoRepository.cambiarEstado(id, false)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Producto desactivado correctamente."
                );

                cargarProductos();
                limpiarFormulario();
            }

        } catch (SQLException e) {

            mostrarError(
                    "No se pudo desactivar: " + e.getMessage()
            );
        }
    }

    private void seleccionarProducto() {

        int fila = tabla.getSelectedRow();

        if (fila == -1) {
            return;
        }

        try {

            int id = (int) modelo.getValueAt(fila, 0);

            Optional<Producto> resultado =
                    productoRepository.buscarPorId(id);

            if (resultado.isEmpty()) {
                return;
            }

            Producto producto = resultado.get();

            txtCodigo.setText(
                    producto.getCodigoBarras() == null
                            ? "" : producto.getCodigoBarras()
            );

            txtNombre.setText(producto.getNombre());

            txtDescripcion.setText(
                    producto.getDescripcion() == null
                            ? "" : producto.getDescripcion()
            );

            txtPrecio.setText(
                    producto.getPrecioUnitario().toPlainString()
            );

            for (int i = 0; i < cbCategoria.getItemCount(); i++) {

                Categoria categoria = cbCategoria.getItemAt(i);

                if (categoria.getIdCategoria()
                        == producto.getIdCategoria()) {

                    cbCategoria.setSelectedIndex(i);
                    break;
                }
            }

        } catch (SQLException e) {

            mostrarError(
                    "No se pudo consultar el producto."
            );
        }
    }

    private void limpiarFormulario() {

        tabla.clearSelection();

        txtCodigo.setText("");
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtPrecio.setText("");
        txtBuscar.setText("");

        if (cbCategoria.getItemCount() > 0) {
            cbCategoria.setSelectedIndex(0);
        }
    }

    private boolean verificarPermisoEdicion() {

        try {

            Sesion.getInstancia().exigirPermiso(
                    Permiso.ADMINISTRAR_PRODUCTOS);

            return true;

        } catch (SecurityException e) {

            mostrarError(e.getMessage());
            return false;
        }
    }

    private void mostrarError(String mensaje) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Aviso",
                JOptionPane.WARNING_MESSAGE
        );
    }
}
