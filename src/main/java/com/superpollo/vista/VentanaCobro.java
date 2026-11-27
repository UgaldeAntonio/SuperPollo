package com.superpollo.vista;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import com.superpollo.modelo.Venta;
import com.superpollo.servicio.CarritoService;
import com.superpollo.servicio.VentaService;
import java.sql.SQLException;

public class VentanaCobro extends JDialog {

    // Colores del sistema
    private static final Color AZUL = new Color(131, 200, 235);
    private static final Color GRIS = new Color(230, 230, 230);
    private static final Color VERDE = new Color(54, 143, 77);
    private static final Color NARANJA = new Color(244, 119, 32);
    private static final Color MORADO = new Color(120, 75, 176);

    private final BigDecimal total;
    private final CarritoService carrito;
    private final VentaService ventaService;
    private final int idUsuario;

    private Venta ventaConfirmada;
    private JTextField txtEfectivo;
    private JLabel lblCambio;
    private JButton btnConfirmar;

    public VentanaCobro(JFrame padre, CarritoService carrito,
                    int idUsuario) {

        super(padre, "SuperPollo - Cobro de venta", true);

        this.carrito = carrito;
        this.idUsuario = idUsuario;
        this.ventaService = new VentaService();

        this.total = carrito.calcularTotal();

        setSize(850, 450);
        setMinimumSize(new Dimension(700, 400));
        setLocationRelativeTo(padre);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        crearEncabezado();
        crearContenido();
    }

    private void crearEncabezado() {

        JPanel encabezado = new JPanel(new BorderLayout());

        encabezado.setBackground(AZUL);
        encabezado.setPreferredSize(new Dimension(0, 65));

        JLabel titulo = new JLabel(
            "Pollería \"Super pollos\"",
            SwingConstants.CENTER
        );

        titulo.setFont(new Font("Arial", Font.BOLD, 24));

        encabezado.add(titulo, BorderLayout.CENTER);

        add(encabezado, BorderLayout.NORTH);
    }

    private void crearContenido() {

        JPanel contenido = new JPanel(new BorderLayout(10, 10));

        contenido.setBackground(GRIS);

        contenido.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        contenido.add(crearPanelTotal(), BorderLayout.NORTH);
        contenido.add(crearPanelPago(), BorderLayout.CENTER);
        contenido.add(crearPanelBotones(), BorderLayout.SOUTH);
        add(contenido, BorderLayout.CENTER);
        
    }

    private JPanel crearPanelTotal() {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(Color.WHITE);

        panel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel lblTitulo = new JLabel("Cobro de venta");

        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));

        JLabel lblTotal = new JLabel(
            "Total a pagar: $" + total.setScale(2)
        );

        lblTotal.setFont(new Font("Arial", Font.BOLD, 28));

        panel.add(lblTitulo, BorderLayout.WEST);
        panel.add(lblTotal, BorderLayout.EAST);

        return panel;
    }

    private JPanel crearPanelPago() {

        JPanel panel = new JPanel(new GridLayout(3, 1, 10, 10));

        panel.setBackground(GRIS);

        JLabel lblMetodo = new JLabel("Metodo de pago: Efectivo");

        lblMetodo.setFont(new Font("Arial", Font.BOLD, 18));

        txtEfectivo = new JTextField();

        txtEfectivo.setFont(new Font("Arial", Font.PLAIN, 24));

        txtEfectivo.setBorder(
            BorderFactory.createTitledBorder("Efectivo recibido")
        );

        lblCambio = new JLabel("$0.00");

        lblCambio.setFont(new Font("Arial", Font.BOLD, 24));

        lblCambio.setForeground(VERDE);

        lblCambio.setBorder(
            BorderFactory.createTitledBorder("Cambio a entregar")
        );

        panel.add(lblMetodo);
        panel.add(txtEfectivo);
        panel.add(lblCambio);

        txtEfectivo.getDocument().addDocumentListener(
            new DocumentListener() {

                @Override
                public void insertUpdate(DocumentEvent e) {
                    calcularCambio();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    calcularCambio();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    calcularCambio();
                }
            }
        );

        return panel;
    }

    private void calcularCambio() {

        btnConfirmar.setEnabled(false);

        try {

            BigDecimal efectivo = new BigDecimal(
                txtEfectivo.getText().trim()
            ).setScale(2);

            BigDecimal cambio = efectivo.subtract(total);

            if (efectivo.signum() <= 0) {

                lblCambio.setText("Efectivo no valido");
                lblCambio.setForeground(Color.RED);

            } else if (cambio.signum() < 0) {

                lblCambio.setText("Efectivo insuficiente");
                lblCambio.setForeground(Color.RED);

            } else {

                lblCambio.setText("$" + cambio.setScale(2));
                lblCambio.setForeground(VERDE);

                btnConfirmar.setEnabled(true);
            }

        } catch (NumberFormatException | ArithmeticException e) {

            lblCambio.setText("$0.00");
            lblCambio.setForeground(VERDE);
        }
    }

    private JPanel crearPanelBotones() {

        JPanel panel = new JPanel(new GridLayout(1, 3, 10, 10));

        panel.setBackground(GRIS);

        JButton btnCancelar = crearBoton("Cancelar", Color.GRAY);

        JButton btnLimpiar = crearBoton("Limpiar", NARANJA);

        btnConfirmar = crearBoton("Confirmar pago", VERDE);

        btnCancelar.addActionListener(e -> dispose());

        btnLimpiar.addActionListener(e -> txtEfectivo.setText(""));

        btnConfirmar.setEnabled(false);
        btnConfirmar.addActionListener(e -> confirmarPago());
        panel.add(btnCancelar);
        panel.add(btnLimpiar);
        panel.add(btnConfirmar);

        return panel;
    }

    private JButton crearBoton(String texto, Color color) {

        JButton boton = new JButton(texto);

        boton.setBackground(color);
        boton.setForeground(Color.WHITE);

        boton.setFont(new Font("Arial", Font.BOLD, 16));

        boton.setFocusPainted(false);

        boton.setPreferredSize(new Dimension(0, 45));

        return boton;
    }

    private void confirmarPago() {

        try {

            BigDecimal efectivo = new BigDecimal(
                txtEfectivo.getText().trim()
            ).setScale(2);

            ventaConfirmada = ventaService.confirmarVenta(
                idUsuario,
                carrito,
                efectivo
            );

            JOptionPane.showMessageDialog(
                this,
                "Venta registrada correctamente",
                "Pago confirmado",
                JOptionPane.INFORMATION_MESSAGE
            );

            dispose();

        } catch (IllegalArgumentException |
                ArithmeticException | SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Error al registrar la venta",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public Venta getVentaConfirmada() {
        return ventaConfirmada;
    }
    
}