
package com.superpollo.vista;

import com.superpollo.modelo.Inventario;
import com.superpollo.modelo.MovimientoInventario;
import com.superpollo.servicio.InventarioService;
import com.superpollo.modelo.Producto;
import com.superpollo.repositorio.ProductoRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import com.superpollo.modelo.Permiso;
import com.superpollo.servicio.Sesion;

public class VentanaInventario extends JFrame {

    private final InventarioService servicio =
            new InventarioService();

    private final ProductoRepository productoRepository =
            new ProductoRepository();

    private JTable tabla;
    private DefaultTableModel modelo;


    private static final Color AZUL =
            new Color(131, 200, 235);

    private static final Color GRIS =
            new Color(230, 230, 230);

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public VentanaInventario() {

        setTitle("SuperPollo - Control de inventario");
        setSize(1000, 600);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        crearEncabezado();
        crearTabla();
        crearBotones();

        cargarInventario();
    }

    private void crearEncabezado() {

        JPanel encabezado = new JPanel(new BorderLayout());

        encabezado.setBackground(AZUL);
        encabezado.setPreferredSize(new Dimension(0, 65));

        JLabel titulo = new JLabel(
                "Control de inventario",
                SwingConstants.CENTER
        );

        titulo.setFont(new Font("Arial", Font.BOLD, 23));

        encabezado.add(titulo, BorderLayout.CENTER);

        add(encabezado, BorderLayout.NORTH);
    }


private void crearTabla() {

    String[] columnas = {
            "ID Producto",
            "Producto",
            "Stock actual",
            "Stock mínimo",
            "Última actualización",
            "Estado de stock",
            "Producto activo"
    };

    modelo = new DefaultTableModel(columnas, 0) {

        @Override
        public boolean isCellEditable(
                int fila, int columna) {
            return false;
        }
    };

    tabla = new JTable(modelo);
    tabla.setRowHeight(30);

    tabla.getColumnModel().getColumn(0).setPreferredWidth(65);
    tabla.getColumnModel().getColumn(1).setPreferredWidth(230);
    tabla.getColumnModel().getColumn(2).setPreferredWidth(90);
    tabla.getColumnModel().getColumn(3).setPreferredWidth(90);
    tabla.getColumnModel().getColumn(4).setPreferredWidth(160);
    tabla.getColumnModel().getColumn(5).setPreferredWidth(110);
    tabla.getColumnModel().getColumn(6).setPreferredWidth(100);

    tabla.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
    );

    JScrollPane scroll = new JScrollPane(tabla);

    JPanel contenedor = new JPanel(new BorderLayout());

    contenedor.setBorder(
            BorderFactory.createTitledBorder(
                    "Existencias de productos"
            )
    );

    contenedor.add(scroll, BorderLayout.CENTER);

    add(contenedor, BorderLayout.CENTER);
}


    private void crearBotones() {

        JPanel botones = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 12)
        );

        botones.setBackground(GRIS);

        JButton btnActualizar =
                new JButton("Actualizar");

        JButton btnStockBajo =
                new JButton("Stock bajo");

        JButton btnEntrada =
                new JButton("Registrar entrada");

        JButton btnSalida =
                new JButton("Registrar salida");

        JButton btnMinimo =
                new JButton("Cambiar stock mínimo");

        JButton btnMovimientos =
                new JButton("Ver movimientos");

        btnActualizar.addActionListener(
                e -> cargarInventario()
        );

        btnStockBajo.addActionListener(
                e -> cargarStockBajo()
        );

        btnEntrada.addActionListener(
                e -> registrarMovimiento(true)
        );

        btnSalida.addActionListener(
                e -> registrarMovimiento(false)
        );

        btnMinimo.addActionListener(
                e -> actualizarStockMinimo()
        );

        btnMovimientos.addActionListener(
                e -> mostrarMovimientos()
        );

        botones.add(btnActualizar);
        botones.add(btnStockBajo);
        botones.add(btnEntrada);
        botones.add(btnSalida);
        botones.add(btnMinimo);
        botones.add(btnMovimientos);

        add(botones, BorderLayout.SOUTH);
    }

    private void cargarInventario() {
        if (!validarPermisoInventario()) {
                return;
        }

        try {

            mostrarInventarios(
                    servicio.listarInventario()
            );

        } catch (SQLException e) {

            mostrarError(
                    "No se pudo consultar el inventario: "
                            + e.getMessage()
            );
        }
    }

    private void cargarStockBajo() {
        if (!validarPermisoInventario()) {
                return;
        }

        try {

            mostrarInventarios(
                    servicio.consultarStockBajo()
            );

        } catch (SQLException e) {

            mostrarError(
                    "No se pudo consultar el stock bajo: "
                            + e.getMessage()
            );
        }
    }

private void mostrarInventarios(
        List<Inventario> inventarios)
        throws SQLException {

    // Consultar todos los productos.
    Map<Integer, Producto> productos = new HashMap<>();

    for (Producto producto : productoRepository.listarTodos()) {

        productos.put(
                producto.getIdProducto(),
                producto
        );
    }

    modelo.setRowCount(0);

    for (Inventario inventario : inventarios) {

        Producto producto = productos.get(
                inventario.getIdProducto()
        );

        String nombre = producto == null
                ? "Producto no encontrado"
                : producto.getNombre();

        String activo = producto == null
                ? "Desconocido"
                : producto.isActivo() ? "Sí" : "No";

        String fecha = inventario.getFechaActualizacion()
                == null
                ? ""
                : inventario.getFechaActualizacion()
                        .format(FORMATO);

        String estado =
                inventario.getStockActual()
                        <= inventario.getStockMinimo()
                        ? "Stock bajo"
                        : "Disponible";

        modelo.addRow(new Object[] {
                inventario.getIdProducto(),
                nombre,
                inventario.getStockActual(),
                inventario.getStockMinimo(),
                fecha,
                estado,
                activo
        });
    }
}


        private void registrarMovimiento(boolean entrada) {

                if (!validarPermisoInventario()) {
                        return;
                }

                Integer idProducto = obtenerIdSeleccionado();

                if (idProducto == null) {
                        mostrarError("Selecciona un producto de la tabla.");
                        return;
                }

                Integer cantidad = solicitarNumero(
                        "Cantidad de unidades:",
                        "Cantidad"
                );

                if (cantidad == null) {
                        return;
                }

                String observaciones = JOptionPane.showInputDialog(
                        this,
                        "Observaciones del movimiento:"
                );

                if (observaciones == null) {
                        return;
                }

                try {

                        // Validar el permiso antes de modificar el inventario.
                        Sesion sesion = Sesion.getInstancia();

                        sesion.exigirPermiso(Permiso.GESTIONAR_INVENTARIO);

                        // Obtener el usuario responsable desde la sesión.
                        int idUsuario = sesion.getUsuario().getId();

                        if (entrada) {

                        servicio.registrarEntrada(
                                idProducto,
                                cantidad,
                                idUsuario,
                                observaciones
                        );

                        } else {

                        servicio.registrarSalida(
                                idProducto,
                                cantidad,
                                idUsuario,
                                observaciones
                        );
                        }

                        JOptionPane.showMessageDialog(
                                this,
                                entrada
                                        ? "Entrada registrada correctamente."
                                        : "Salida registrada correctamente."
                        );

                        cargarInventario();

                } catch (IllegalArgumentException | SQLException | SecurityException e) {

                        mostrarError(e.getMessage());
                }
        }

    private void actualizarStockMinimo() {
        if (!validarPermisoInventario()) {
                return;
        }

        Integer idProducto = obtenerIdSeleccionado();

        if (idProducto == null) {
            mostrarError("Selecciona un producto.");
            return;
        }

        Integer minimo = solicitarNumero(
                "Escribe el nuevo stock mínimo:",
                "Stock mínimo"
        );

        if (minimo == null) {
            return;
        }

        try {

            boolean actualizado =
                    servicio.actualizarStockMinimo(
                            idProducto,
                            minimo
                    );

            if (actualizado) {

                JOptionPane.showMessageDialog(
                        this,
                        "Stock mínimo actualizado."
                );

                cargarInventario();

            } else {

                mostrarError("No se encontró el producto.");
            }

        } catch (IllegalArgumentException | SQLException | SecurityException e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarMovimientos() {
        if (!validarPermisoInventario()) {
                return;
        }

        Integer idProducto = obtenerIdSeleccionado();

        if (idProducto == null) {
            mostrarError("Selecciona un producto.");
            return;
        }

        try {

            List<MovimientoInventario> movimientos =
                    servicio.consultarMovimientos(idProducto);

            if (movimientos.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Este producto todavía no tiene movimientos."
                );

                return;
            }

            StringBuilder texto = new StringBuilder();

            for (MovimientoInventario movimiento : movimientos) {

                texto.append("Movimiento: ")
                        .append(movimiento.getIdMovimiento())
                        .append("\nTipo: ")
                        .append(movimiento.getTipoMovimiento())
                        .append("\nCantidad: ")
                        .append(movimiento.getCantidad())
                        .append("\nFecha: ")
                        .append(movimiento.getFechaHora())
                        .append("\nObservaciones: ")
                        .append(movimiento.getObservaciones())
                        .append("\n-------------------------\n");
            }

            JTextArea area = new JTextArea(
                    texto.toString(), 20, 45
            );

            area.setEditable(false);

            JOptionPane.showMessageDialog(
                    this,
                    new JScrollPane(area),
                    "Historial de movimientos",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException e) {

            mostrarError(
                    "No se pudo consultar el historial: "
                            + e.getMessage()
            );
        }
    }

    private Integer obtenerIdSeleccionado() {

        int fila = tabla.getSelectedRow();

        if (fila == -1) {
            return null;
        }

        int filaModelo = tabla.convertRowIndexToModel(fila);

        return (Integer) modelo.getValueAt(filaModelo, 0);
    }

    private Integer solicitarNumero(
            String mensaje, String titulo) {

        String respuesta = JOptionPane.showInputDialog(
                this,
                mensaje,
                titulo,
                JOptionPane.QUESTION_MESSAGE
        );

        if (respuesta == null) {
            return null;
        }

        try {
            return Integer.parseInt(respuesta.trim());

        } catch (NumberFormatException e) {

            mostrarError("Debes introducir un número entero.");
            return null;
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

    private boolean validarPermisoInventario() {

        try {

                Sesion.getInstancia().exigirPermiso(
                        Permiso.GESTIONAR_INVENTARIO
                );

                return true;

        } catch (SecurityException e) {

                mostrarError(e.getMessage());

                return false;
        }
        }

}
