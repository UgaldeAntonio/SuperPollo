package com.superpollo.vista;

import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import com.superpollo.modelo.ArticuloVenta;
import com.superpollo.repositorio.CatalogoVentaRepository;
import java.sql.SQLException;
import com.superpollo.servicio.CarritoMariaDBService;
import com.superpollo.modelo.DetalleReserva;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import com.superpollo.modelo.Venta;
import com.superpollo.servicio.TicketService;

import java.util.List;
import java.util.ArrayList;
import java.util.Locale;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class VentanaVentas extends JFrame {

    // Colores del sistema
    private static final Color AZUL = new Color(131, 200, 235);
    private static final Color GRIS = new Color(230, 230, 230);
    private static final Color VERDE = new Color(54, 143, 77);
    private static final Color NARANJA = new Color(244, 119, 32);
    private static final Color MORADO = new Color(120, 75, 176);

    private JSpinner spCantidad;
    private JComboBox<ArticuloVenta> cbProducto;
    private JButton btnAgregar;
    private JTable tablaCarrito;
    private DefaultTableModel modeloTabla;
    private JLabel lblSubtotal;
    private JLabel lblTotal;
    private JButton btnRemover;
    private JButton btnCancelarNota;
    private JButton btnCobrar;

    private final CatalogoVentaRepository catalogo =
            new CatalogoVentaRepository();

    private final CarritoMariaDBService carrito;
    private final int idCaja;

    private List<DetalleReserva> detalles = new ArrayList<>();

    private Timer temporizador;
    private boolean cobrando;
    private boolean datosValidos;
    private JButton btnCantidad;
    private Venta ultimaVenta;

    private JTextField txtBuscarProducto;
    private JComboBox<String> cbCategoria;

    private final int idUsuario;
    private final String nombreUsuario;

    private List<ArticuloVenta> articulos = new ArrayList<>();

    public VentanaVentas(int idUsuario, String nombreUsuario) {

        this(idUsuario, nombreUsuario, 1);
    }

    public VentanaVentas(int idUsuario, String nombreUsuario,
            int idCaja) {

        if (idCaja <= 0) {
            throw new IllegalArgumentException("Caja no valida");
        }

        this.idCaja = idCaja;

        this.carrito = new CarritoMariaDBService(
                idCaja, idUsuario);

        if (idUsuario <= 0) {
            throw new IllegalArgumentException("Usuario no valido");
        }

        if (nombreUsuario == null || nombreUsuario.isBlank()) {

            throw new IllegalArgumentException(
                    "Nombre de usuario no valido");
        }

        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario.trim();

        setTitle("SuperPollo - Registro de ventas");
        setSize(1100, 650);
        setMinimumSize(new Dimension(900, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());

        crearEncabezado();
        crearMenuLateral();
        crearContenido();
        cargarArticulos();
        configurarFiltros();
        actualizarPantalla();

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {
                salirVentana();
            }

            @Override
            public void windowClosed(WindowEvent e) {

                if (temporizador != null) {
                    temporizador.stop();
                }
            }
        });

        temporizador = new Timer(5000, e -> {

            if (!cobrando
                    && !cbProducto.isPopupVisible()
                    && !cbCategoria.isPopupVisible()) {

                actualizarPantalla();
            }
        });

        temporizador.start();
    }

    private void crearEncabezado() {

        JPanel encabezado = new JPanel(new BorderLayout());

        encabezado.setBackground(AZUL);
        encabezado.setPreferredSize(new Dimension(0, 65));

        encabezado.setBorder(
                BorderFactory.createEmptyBorder(8, 15, 8, 15));

        // Informacion de la sucursal
        JLabel sucursal = new JLabel(
                "<html>Tolcayuca Hidalgo<br>Caja #"
                + idCaja + "</html>");

        sucursal.setFont(new Font("Arial", Font.BOLD, 12));
        sucursal.setPreferredSize(new Dimension(180, 0));

        // Nombre del negocio
        JLabel titulo = new JLabel(
                "Pollería \"Super pollos\"",
                SwingConstants.CENTER);

        titulo.setFont(new Font("Arial", Font.BOLD, 24));

        // Informacion del cajero
        JLabel usuario = new JLabel(
                "<html>Cajero: " + nombreUsuario + "<br>"
                + "Turno No. 1<br>MariaDB</html>");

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
                BorderFactory.createMatteBorder(
                        0, 0, 0, 3, MORADO));

        JButton btnNuevaNota = crearBotonMenu("Nueva nota");
        JButton btnImprimir = crearBotonMenu("Imprimir");
        JButton btnSalir = crearBotonMenu("Salir");

        btnNuevaNota.addActionListener(e -> cancelarNota());
        btnSalir.addActionListener(e -> salirVentana());
        btnImprimir.addActionListener(e -> reimprimirTicket());

        menu.add(Box.createVerticalStrut(15));
        menu.add(btnNuevaNota);

        menu.add(Box.createVerticalStrut(10));
        menu.add(btnImprimir);

        menu.add(Box.createVerticalGlue());

        menu.add(btnSalir);
        menu.add(Box.createVerticalStrut(15));

        add(menu, BorderLayout.WEST);
    }

    private void crearContenido() {

        JPanel contenido = new JPanel(new BorderLayout(10, 10));

        contenido.setBackground(GRIS);

        contenido.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel panelSuperior = new JPanel(new BorderLayout(10, 10));

        panelSuperior.setBackground(GRIS);

        panelSuperior.add(
                crearPanelBusqueda(), BorderLayout.NORTH);

        panelSuperior.add(
                crearSelectorProductos(), BorderLayout.CENTER);

        contenido.add(panelSuperior, BorderLayout.NORTH);

        contenido.add(
                crearTablaCarrito(), BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new BorderLayout(0, 10));

        panelInferior.setOpaque(false);

        panelInferior.add(
                crearPanelTotales(), BorderLayout.NORTH);

        panelInferior.add(
                crearPanelBotones(), BorderLayout.SOUTH);

        contenido.add(panelInferior, BorderLayout.SOUTH);

        add(contenido, BorderLayout.CENTER);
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

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        boton.setMargin(new Insets(5, 2, 5, 2));

        return boton;
    }

    private JPanel crearSelectorProductos() {

        JPanel selector = new JPanel(new BorderLayout(10, 5));

        selector.setOpaque(false);

        // Cantidad
        JPanel panelCantidad = new JPanel(new BorderLayout(5, 5));

        panelCantidad.setOpaque(false);

        JLabel lblCantidad = new JLabel("Cantidad");

        spCantidad = new JSpinner(
                new SpinnerNumberModel(1, 1, 999, 1));

        spCantidad.setPreferredSize(new Dimension(90, 35));

        panelCantidad.add(lblCantidad, BorderLayout.NORTH);
        panelCantidad.add(spCantidad, BorderLayout.CENTER);

        // Producto
        JPanel panelProducto = new JPanel(new BorderLayout(5, 5));

        panelProducto.setOpaque(false);

        JLabel lblProducto = new JLabel("Producto");

        cbProducto = new JComboBox<>();

        cbProducto.setPreferredSize(new Dimension(300, 35));

        panelProducto.add(lblProducto, BorderLayout.NORTH);
        panelProducto.add(cbProducto, BorderLayout.CENTER);

        // Boton agregar
        btnAgregar = new JButton("+");

        btnAgregar.setFont(new Font("Arial", Font.BOLD, 25));
        btnAgregar.setBackground(VERDE);
        btnAgregar.setForeground(Color.WHITE);
        btnAgregar.setFocusPainted(false);
        btnAgregar.setPreferredSize(new Dimension(55, 35));

        btnAgregar.addActionListener(e -> agregarArticulo());

        JPanel panelBoton = new JPanel(new BorderLayout());

        panelBoton.setOpaque(false);
        panelBoton.add(btnAgregar, BorderLayout.SOUTH);

        selector.add(panelCantidad, BorderLayout.WEST);
        selector.add(panelProducto, BorderLayout.CENTER);
        selector.add(panelBoton, BorderLayout.EAST);

        return selector;
    }

    private JScrollPane crearTablaCarrito() {

        String[] columnas = {
            "Cantidad",
            "Producto",
            "Precio unitario",
            "Importe"
        };

        modeloTabla = new DefaultTableModel(columnas, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaCarrito = new JTable(modeloTabla);

        tablaCarrito.setFont(new Font("Arial", Font.PLAIN, 14));
        tablaCarrito.setRowHeight(30);
        tablaCarrito.setBackground(Color.WHITE);
        tablaCarrito.setGridColor(Color.LIGHT_GRAY);
        tablaCarrito.setShowGrid(true);
        tablaCarrito.setFillsViewportHeight(true);

        tablaCarrito.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14));

        tablaCarrito.getTableHeader().setReorderingAllowed(false);

        tablaCarrito.getColumnModel()
                .getColumn(0).setPreferredWidth(80);

        tablaCarrito.getColumnModel()
                .getColumn(1).setPreferredWidth(400);

        tablaCarrito.getColumnModel()
                .getColumn(2).setPreferredWidth(150);

        tablaCarrito.getColumnModel()
                .getColumn(3).setPreferredWidth(150);

        return new JScrollPane(tablaCarrito);
    }

    private JPanel crearPanelTotales() {

        JPanel panel = new JPanel(new GridLayout(1, 2, 15, 0));

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                Color.LIGHT_GRAY),
                        BorderFactory.createEmptyBorder(
                                12, 15, 12, 15)));

        lblSubtotal = new JLabel("Subtotal: $0.00");

        lblSubtotal.setFont(new Font("Arial", Font.PLAIN, 18));

        lblTotal = new JLabel("Total: $0.00");

        lblTotal.setFont(new Font("Arial", Font.BOLD, 24));

        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);

        panel.add(lblSubtotal);
        panel.add(lblTotal);

        return panel;
    }

    private JPanel crearPanelBotones() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 15, 5));

        panel.setOpaque(false);

        btnRemover = crearBotonOperacion(
                "Remover", Color.GRAY);

        btnCancelarNota = crearBotonOperacion(
                "Cancelar nota", NARANJA);

        btnCobrar = crearBotonOperacion(
                "Cobrar", VERDE);

        btnCantidad = crearBotonOperacion(
                "Cambiar cantidad", MORADO);

        btnCantidad.addActionListener(e -> cambiarCantidad());
        btnRemover.addActionListener(e -> removerArticulo());
        btnCancelarNota.addActionListener(e -> cancelarNota());
        btnCobrar.addActionListener(e -> abrirCobro());

        panel.add(btnCantidad);
        panel.add(btnRemover);
        panel.add(btnCancelarNota);
        panel.add(btnCobrar);

        return panel;
    }

    private JButton crearBotonOperacion(
            String texto, Color color) {

        JButton boton = new JButton(texto);

        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Arial", Font.BOLD, 14));

        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setPreferredSize(new Dimension(160, 40));

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        return boton;
    }

    private void cargarArticulos() {

        try {

            recargarCatalogo();

        } catch (SQLException e) {

            mostrarError(e);
        }
    }

    private void recargarCatalogo() throws SQLException {

        String categoria =
                (String) cbCategoria.getSelectedItem();

        ArticuloVenta anterior =
                (ArticuloVenta) cbProducto.getSelectedItem();

        articulos = catalogo.listarArticulos();

        java.util.Set<String> categorias =
                new java.util.TreeSet<>();

        for (ArticuloVenta articulo : articulos) {

            categorias.add(articulo.getCategoria());
        }

        List<String> nuevas = new ArrayList<>();

        nuevas.add("Todas");
        nuevas.addAll(categorias);

        boolean iguales =
                cbCategoria.getItemCount() == nuevas.size();

        for (int i = 0; iguales && i < nuevas.size(); i++) {

            iguales = nuevas.get(i)
                    .equals(cbCategoria.getItemAt(i));
        }

        if (!iguales) {

            cbCategoria.setModel(
                    new DefaultComboBoxModel<>(
                            nuevas.toArray(new String[0])));

            cbCategoria.setSelectedItem(
                    nuevas.contains(categoria)
                            ? categoria : "Todas");
        }

        filtrarArticulos();

        if (anterior != null) {

            for (int i = 0; i < cbProducto.getItemCount(); i++) {

                ArticuloVenta actual = cbProducto.getItemAt(i);

                if (actual.getId() == anterior.getId()
                        && actual.esCombo() == anterior.esCombo()) {

                    cbProducto.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void actualizarPantalla() {

        try {

            int fila = tablaCarrito.getSelectedRow();

            Integer seleccionado =
                    fila >= 0 && fila < detalles.size()
                    ? detalles.get(fila).getIdDetalle()
                    : null;

            detalles = carrito.consultar();

            modeloTabla.setRowCount(0);

            BigDecimal total = BigDecimal.ZERO;

            for (DetalleReserva detalle : detalles) {

                modeloTabla.addRow(new Object[] {
                    detalle.getCantidad(),
                    detalle.getNombre(),
                    "$" + detalle.getPrecioUnitario(),
                    "$" + detalle.getSubtotal()
                });

                total = total.add(detalle.getSubtotal());
            }

            if (seleccionado != null) {

                for (int i = 0; i < detalles.size(); i++) {

                    if (detalles.get(i).getIdDetalle()
                            == seleccionado) {

                        tablaCarrito.setRowSelectionInterval(i, i);
                        break;
                    }
                }
            }

            lblSubtotal.setText(
                    "Subtotal: $" + total.setScale(2));

            lblTotal.setText(
                    "Total: $" + total.setScale(2));

            datosValidos = true;

            recargarCatalogo();

        } catch (SQLException e) {

            datosValidos = false;

            lblTotal.setText(
                    "Sin conexion o datos no disponibles");
        }

        btnAgregar.setEnabled(
                datosValidos && cbProducto.getItemCount() > 0);

        btnCobrar.setEnabled(
                datosValidos && !detalles.isEmpty());

        btnRemover.setEnabled(
                datosValidos && !detalles.isEmpty());

        btnCantidad.setEnabled(
                datosValidos && !detalles.isEmpty());
    }

    private void agregarArticulo() {

        ArticuloVenta articulo =
                (ArticuloVenta) cbProducto.getSelectedItem();

        if (articulo == null || !datosValidos) {
            return;
        }

        try {

            spCantidad.commitEdit();

            carrito.agregar(
                    articulo, (int) spCantidad.getValue());

            spCantidad.setValue(1);

        } catch (Exception e) {

            mostrarError(e);

        } finally {

            actualizarPantalla();
        }
    }

    private DetalleReserva detalleSeleccionado() {

        int fila = tablaCarrito.getSelectedRow();

        if (fila < 0 || fila >= detalles.size()) {

            JOptionPane.showMessageDialog(
                    this, "Selecciona un articulo del carrito");

            return null;
        }

        return detalles.get(fila);
    }

    private void removerArticulo() {

        DetalleReserva detalle = detalleSeleccionado();

        if (detalle == null || !datosValidos) {
            return;
        }

        try {

            carrito.eliminar(detalle.getIdDetalle());

        } catch (SQLException e) {

            mostrarError(e);

        } finally {

            actualizarPantalla();
        }
    }

    private void cambiarCantidad() {

        DetalleReserva detalle = detalleSeleccionado();

        if (detalle == null || !datosValidos) {
            return;
        }

        JSpinner cantidad = new JSpinner(
                new SpinnerNumberModel(
                        detalle.getCantidad(),
                        1,
                        Math.max(999, detalle.getCantidad()),
                        1));

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                cantidad,
                "Nueva cantidad",
                JOptionPane.OK_CANCEL_OPTION);

        if (respuesta != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            cantidad.commitEdit();

            carrito.modificar(
                    detalle.getIdDetalle(),
                    (int) cantidad.getValue());

        } catch (Exception e) {

            mostrarError(e);

        } finally {

            actualizarPantalla();
        }
    }

    private void cancelarNota() {

        if (!carrito.tieneReserva()) {
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "Deseas cancelar la nota actual?",
                "Cancelar nota",
                JOptionPane.YES_NO_OPTION);

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            carrito.cancelar();

            spCantidad.setValue(1);

        } catch (SQLException e) {

            mostrarError(e);

        } finally {

            actualizarPantalla();
        }
    }

    private void salirVentana() {

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "Deseas salir de la ventana de ventas?",
                "Salir",
                JOptionPane.YES_NO_OPTION);

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            carrito.cancelar();

            temporizador.stop();

            dispose();

        } catch (SQLException e) {

            mostrarError(e);
        }
    }

    private void abrirCobro() {

        if (!datosValidos) {
            return;
        }

        cobrando = true;

        try {

            BigDecimal total = carrito.prepararCobro();

            VentanaCobro ventana = new VentanaCobro(
                    this, carrito, total);

            ventana.setVisible(true);

            Venta venta = ventana.getVentaConfirmada();

            if (venta != null) {

                ultimaVenta = venta;

                actualizarPantalla();

                mostrarTicket(venta);
            }

        } catch (SQLException e) {

            mostrarError(e);

        } finally {

            cobrando = false;

            actualizarPantalla();
        }
    }

    private void mostrarError(Exception e) {

        JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Aviso",
                JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarTicket(Venta venta) {

        try {

            TicketService ticketService = new TicketService();

            String ticket = ticketService.generarTicket(venta);

            VentanaTicket ventana = new VentanaTicket(
                    this, ticket);

            ventana.setVisible(true);

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "La venta se registro, pero no se pudo generar el ticket",
                    "Error de ticket",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void reimprimirTicket() {

        if (ultimaVenta == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "No hay ventas para imprimir",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        mostrarTicket(ultimaVenta);
    }

    private JPanel crearPanelBusqueda() {

        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 0));

        panel.setBackground(GRIS);

        txtBuscarProducto = new JTextField();

        txtBuscarProducto.setBorder(
                BorderFactory.createTitledBorder(
                        "Buscar producto"));

        cbCategoria = new JComboBox<>();

        cbCategoria.setBorder(
                BorderFactory.createTitledBorder("Categoria"));

        cbCategoria.addItem("Todas");

        panel.add(txtBuscarProducto);
        panel.add(cbCategoria);

        return panel;
    }

    private void filtrarArticulos() {

        String busqueda = txtBuscarProducto.getText()
                .trim().toLowerCase(Locale.ROOT);

        String categoria =
                (String) cbCategoria.getSelectedItem();

        cbProducto.removeAllItems();

        for (ArticuloVenta articulo : articulos) {

            boolean coincideNombre = articulo.getNombre()
                    .toLowerCase(Locale.ROOT)
                    .contains(busqueda);

            boolean coincideCategoria =
                    categoria == null
                    || "Todas".equals(categoria)
                    || articulo.getCategoria().equals(categoria);

            if (coincideNombre && coincideCategoria) {

                cbProducto.addItem(articulo);
            }
        }

        btnAgregar.setEnabled(
                datosValidos && cbProducto.getItemCount() > 0);
    }

    private void configurarFiltros() {

        txtBuscarProducto.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        filtrarArticulos();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        filtrarArticulos();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        filtrarArticulos();
                    }
                });

        cbCategoria.addActionListener(
                e -> filtrarArticulos());
    }
}