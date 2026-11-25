package com.superpollo.vista;

import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;

public class VentanaVentas extends JFrame {

    // Colores del sistema
    private static final Color AZUL = new Color(131, 200, 235);
    private static final Color GRIS = new Color(230, 230, 230);
    private static final Color VERDE = new Color(54, 143, 77);
    private static final Color NARANJA = new Color(244, 119, 32);
    private static final Color MORADO = new Color(120, 75, 176);
    private JSpinner spCantidad;
    private JComboBox<String> cbProducto;
    private JButton btnAgregar;
    private JTable tablaCarrito;
    private DefaultTableModel modeloTabla;

    public VentanaVentas() {

        setTitle("SuperPollo - Registro de ventas");
        setSize(1100, 650);
        setMinimumSize(new Dimension(900, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        crearEncabezado();
        crearMenuLateral();
        crearContenido();
    }

    private void crearEncabezado() {

        JPanel encabezado = new JPanel(new BorderLayout());

        encabezado.setBackground(AZUL);
        encabezado.setPreferredSize(new Dimension(0, 65));

        encabezado.setBorder(
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        );

        // Informacion de la sucursal
        JLabel sucursal = new JLabel(
            "<html>Tolcayuca Hidalgo<br>Caja #1</html>"
        );

        sucursal.setFont(new Font("Arial", Font.BOLD, 12));
        sucursal.setPreferredSize(new Dimension(180, 0));

        // Nombre del negocio
        JLabel titulo = new JLabel(
            "Pollería \"Super pollos\"",
            SwingConstants.CENTER
        );

        titulo.setFont(new Font("Arial", Font.BOLD, 24));

        // Informacion del cajero
        JLabel usuario = new JLabel(
            "<html>Cajero: Usuario de prueba<br>"
            + "Turno No. 1<br>Modo Local</html>"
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
            BorderFactory.createMatteBorder(
                0, 0, 0, 3, MORADO
            )
        );

        JButton btnNuevaNota = crearBotonMenu("Nueva nota");
        JButton btnImprimir = crearBotonMenu("Imprimir");
        JButton btnSalir = crearBotonMenu("Salir");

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
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        contenido.add(crearSelectorProductos(), BorderLayout.NORTH);
        contenido.add(crearTablaCarrito(), BorderLayout.CENTER);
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
            new Cursor(Cursor.HAND_CURSOR)
        );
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
            new SpinnerNumberModel(1, 1, 999, 1)
        );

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
            new Font("Arial", Font.BOLD, 14)
        );

        tablaCarrito.getTableHeader().setReorderingAllowed(false);

        tablaCarrito.getColumnModel().getColumn(0).setPreferredWidth(80);
        tablaCarrito.getColumnModel().getColumn(1).setPreferredWidth(400);
        tablaCarrito.getColumnModel().getColumn(2).setPreferredWidth(150);
        tablaCarrito.getColumnModel().getColumn(3).setPreferredWidth(150);

        return new JScrollPane(tablaCarrito);
    }
}