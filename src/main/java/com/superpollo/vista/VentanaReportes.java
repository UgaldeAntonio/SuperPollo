package com.superpollo.vista;

import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;

import com.superpollo.modelo.ResumenVenta;
import com.superpollo.modelo.Venta;
import com.superpollo.repositorio.ReporteVentaRepository;
import com.superpollo.servicio.TicketService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class VentanaReportes extends JFrame {

    private static final Color AZUL = new Color(131, 200, 235);
    private static final Color GRIS = new Color(230, 230, 230);
    private static final Color VERDE = new Color(54, 143, 77);
    private static final Color NARANJA = new Color(244, 119, 32);

    private JTextField txtFechaInicio;
    private JTextField txtFechaFin;
    private JComboBox<String> cbCaja;

    private JButton btnConsultar;
    private JButton btnTodas;
    private JButton btnActualizar;

    private JLabel lblCantidadVentas;
    private JLabel lblIngresos;

    private JTable tablaVentas;
    private DefaultTableModel modeloTabla;

    private boolean filtroFechaActivo;

    private final ReporteVentaRepository repositorio =
            new ReporteVentaRepository();

    public VentanaReportes() {

        setTitle("SuperPollo - Reportes de ventas");

        setSize(1200, 650);
        setMinimumSize(new Dimension(1000, 550));

        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        crearEncabezado();
        crearContenido();
        cargarTodasLasVentas();
    }

    private void crearEncabezado() {

        JPanel encabezado = new JPanel(new BorderLayout());

        encabezado.setBackground(AZUL);
        encabezado.setPreferredSize(new Dimension(0, 65));

        JLabel titulo = new JLabel(
                "Reporte de ventas",
                SwingConstants.CENTER);

        titulo.setFont(new Font("Arial", Font.BOLD, 24));

        encabezado.add(titulo, BorderLayout.CENTER);

        add(encabezado, BorderLayout.NORTH);
    }

    private JPanel crearPanelFiltros() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 10));

        panel.setBackground(GRIS);

        JLabel lblInicio = new JLabel("Fecha inicial:");

        txtFechaInicio = new JTextField(10);

        txtFechaInicio.setText(
                LocalDate.now().withDayOfMonth(1).toString());

        JLabel lblFin = new JLabel("Fecha final:");

        txtFechaFin = new JTextField(10);

        txtFechaFin.setText(LocalDate.now().toString());

        JLabel lblCaja = new JLabel("Caja:");

        cbCaja = new JComboBox<>(new String[] {
            "Todas",
            "Caja 1",
            "Caja 2",
            "Caja 3"
        });

        btnConsultar = new JButton("Consultar");
        btnConsultar.setBackground(VERDE);
        btnConsultar.setForeground(Color.WHITE);

        btnTodas = new JButton("Todas las ventas");
        btnTodas.setBackground(NARANJA);
        btnTodas.setForeground(Color.WHITE);

        btnActualizar = new JButton("Actualizar");
        btnActualizar.setBackground(AZUL);

        panel.add(lblInicio);
        panel.add(txtFechaInicio);

        panel.add(lblFin);
        panel.add(txtFechaFin);

        panel.add(lblCaja);
        panel.add(cbCaja);

        panel.add(btnConsultar);
        panel.add(btnTodas);
        panel.add(btnActualizar);

        btnConsultar.addActionListener(e -> consultarPorFecha());

        btnTodas.addActionListener(e -> {

            filtroFechaActivo = false;

            cbCaja.setSelectedIndex(0);

            cargarTodasLasVentas();
        });

        btnActualizar.addActionListener(e -> actualizarReporte());

        cbCaja.addActionListener(e -> actualizarReporte());

        return panel;
    }

    private JPanel crearPanelResumen() {

        JPanel panel = new JPanel(
                new GridLayout(1, 2, 15, 0));

        panel.setBackground(GRIS);

        lblCantidadVentas = new JLabel(
                "Ventas realizadas: 0",
                SwingConstants.CENTER);

        lblCantidadVentas.setFont(
                new Font("Arial", Font.BOLD, 24));

        lblCantidadVentas.setOpaque(true);
        lblCantidadVentas.setBackground(Color.WHITE);

        lblIngresos = new JLabel(
                "Ingresos totales: $0.00",
                SwingConstants.CENTER);

        lblIngresos.setFont(
                new Font("Arial", Font.BOLD, 24));

        lblIngresos.setOpaque(true);
        lblIngresos.setBackground(Color.WHITE);
        lblIngresos.setForeground(VERDE);

        panel.setPreferredSize(new Dimension(0, 80));

        panel.add(lblCantidadVentas);
        panel.add(lblIngresos);

        return panel;
    }

    private JScrollPane crearTablaVentas() {

        String[] columnas = {
            "Venta",
            "Folio",
            "Fecha",
            "Caja",
            "Cajero ID",
            "Total",
            "Estado"
        };

        modeloTabla = new DefaultTableModel(columnas, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {

                return false;
            }
        };

        tablaVentas = new JTable(modeloTabla);

        tablaVentas.setRowHeight(30);

        tablaVentas.setFont(
                new Font("Arial", Font.PLAIN, 14));

        tablaVentas.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14));

        tablaVentas.getTableHeader()
                .setReorderingAllowed(false);

        tablaVentas.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        tablaVentas.setFillsViewportHeight(true);

        tablaVentas.getColumnModel()
                .getColumn(0).setPreferredWidth(50);

        tablaVentas.getColumnModel()
                .getColumn(1).setPreferredWidth(300);

        tablaVentas.getColumnModel()
                .getColumn(2).setPreferredWidth(170);

        tablaVentas.getColumnModel()
                .getColumn(3).setPreferredWidth(60);

        tablaVentas.getColumnModel()
                .getColumn(4).setPreferredWidth(80);

        tablaVentas.getColumnModel()
                .getColumn(5).setPreferredWidth(100);

        tablaVentas.getColumnModel()
                .getColumn(6).setPreferredWidth(120);

        return new JScrollPane(tablaVentas);
    }

    private void crearContenido() {

        JPanel contenido = new JPanel(
                new BorderLayout(10, 15));

        contenido.setBackground(GRIS);

        contenido.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15));

        JPanel panelSuperior = new JPanel(
                new BorderLayout(10, 10));

        panelSuperior.setBackground(GRIS);

        panelSuperior.add(
                crearPanelFiltros(), BorderLayout.NORTH);

        panelSuperior.add(
                crearPanelResumen(), BorderLayout.CENTER);

        contenido.add(panelSuperior, BorderLayout.NORTH);

        contenido.add(
                crearTablaVentas(), BorderLayout.CENTER);

        contenido.add(
                crearPanelBotones(), BorderLayout.SOUTH);

        add(contenido, BorderLayout.CENTER);
    }

    private void mostrarVentas(List<ResumenVenta> ventas) {

        modeloTabla.setRowCount(0);

        BigDecimal ingresos = BigDecimal.ZERO;

        int cantidadVentas = 0;

        int cajaSeleccionada = cbCaja.getSelectedIndex();

        DateTimeFormatter formato =
                DateTimeFormatter.ofPattern(
                        "dd/MM/yyyy HH:mm:ss");

        for (ResumenVenta venta : ventas) {

            // Aplicar el filtro de caja
            if (cajaSeleccionada != 0
                    && venta.getIdCaja() != cajaSeleccionada) {

                continue;
            }

            String fecha = LocalDateTime.parse(
                    venta.getFecha()).format(formato);

            modeloTabla.addRow(new Object[] {
                venta.getIdVenta(),
                venta.getFolio(),
                fecha,
                venta.getIdCaja(),
                venta.getIdUsuario(),
                "$" + venta.getTotal().setScale(2),
                venta.getEstado()
            });

            // Contabilizar solo las ventas completadas
            if ("COMPLETADA".equals(venta.getEstado())) {

                ingresos = ingresos.add(venta.getTotal());

                cantidadVentas++;
            }
        }

        lblCantidadVentas.setText(
                "Ventas realizadas: " + cantidadVentas);

        lblIngresos.setText(
                "Ingresos totales: $" + ingresos.setScale(2));
    }

    private void cargarTodasLasVentas() {

        try {

            mostrarVentas(repositorio.listarVentas());

            filtroFechaActivo = false;

        } catch (SQLException e) {

            mostrarErrorConsulta(e);
        }
    }

    private void consultarPorFecha() {

        try {

            LocalDate inicio = LocalDate.parse(
                    txtFechaInicio.getText().trim());

            LocalDate fin = LocalDate.parse(
                    txtFechaFin.getText().trim());

            if (inicio.isAfter(fin)) {

                JOptionPane.showMessageDialog(
                        this,
                        "La fecha inicial no puede ser mayor a la final",
                        "Aviso",
                        JOptionPane.WARNING_MESSAGE);

                return;
            }

            mostrarVentas(
                    repositorio.listarVentasPorFecha(
                            inicio, fin));

            filtroFechaActivo = true;

        } catch (DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ingresa fechas validas con el formato AAAA-MM-DD",
                    "Fecha no valida",
                    JOptionPane.WARNING_MESSAGE);

        } catch (SQLException e) {

            mostrarErrorConsulta(e);
        }
    }

    private void actualizarReporte() {

        if (filtroFechaActivo) {

            consultarPorFecha();

        } else {

            cargarTodasLasVentas();
        }
    }

    private void mostrarErrorConsulta(SQLException e) {

        modeloTabla.setRowCount(0);

        lblCantidadVentas.setText(
                "Ventas no disponibles");

        lblIngresos.setText(
                "Ingresos no disponibles");

        JOptionPane.showMessageDialog(
                this,
                "No se pudieron consultar las ventas\n"
                        + e.getMessage(),
                "Error de consulta",
                JOptionPane.ERROR_MESSAGE);
    }

    private JPanel crearPanelBotones() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        panel.setBackground(GRIS);

        JButton btnCerrar = new JButton("Cerrar");

        btnCerrar.setBackground(Color.GRAY);
        btnCerrar.setForeground(Color.WHITE);

        btnCerrar.setFont(
                new Font("Arial", Font.BOLD, 16));

        btnCerrar.setPreferredSize(
                new Dimension(150, 45));

        JButton btnVerTicket = new JButton("Ver ticket");

        btnVerTicket.setBackground(VERDE);
        btnVerTicket.setForeground(Color.WHITE);

        btnVerTicket.setFont(
                new Font("Arial", Font.BOLD, 16));

        btnVerTicket.setPreferredSize(
                new Dimension(150, 45));

        btnCerrar.addActionListener(e -> dispose());

        btnVerTicket.addActionListener(e -> verTicket());

        panel.add(btnCerrar);
        panel.add(btnVerTicket);

        return panel;
    }

    private void verTicket() {

        int fila = tablaVentas.getSelectedRow();

        if (fila == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona una venta",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        int filaModelo =
                tablaVentas.convertRowIndexToModel(fila);

        int idVenta = (int) modeloTabla.getValueAt(
                filaModelo, 0);

        try {

            Venta venta = repositorio.buscarVentaPorId(
                    idVenta);

            if (venta == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "No se encontro la venta",
                        "Aviso",
                        JOptionPane.WARNING_MESSAGE);

                return;
            }

            TicketService ticketService =
                    new TicketService();

            String ticket =
                    ticketService.generarTicket(venta);

            VentanaTicket ventana =
                    new VentanaTicket(this, ticket);

            ventana.setVisible(true);

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo recuperar el ticket\n"
                            + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}