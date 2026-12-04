package com.superpollo.vista;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import com.superpollo.modelo.Venta;
import com.superpollo.servicio.CarritoMariaDBService;

public class VentanaCobro extends JDialog {

    private static final Color AZUL = new Color(131, 200, 235);
    private static final Color GRIS = new Color(230, 230, 230);
    private static final Color VERDE = new Color(54, 143, 77);
    private static final Color NARANJA = new Color(244, 119, 32);

    private final BigDecimal total;
    private final CarritoMariaDBService carrito;

    private Venta ventaConfirmada;

    private final JTextField txtEfectivo = new JTextField();
    private final JLabel lblCambio = new JLabel("$0.00");
    private final JButton btnConfirmar =
            crearBoton("Confirmar pago", VERDE);

    public VentanaCobro(JFrame padre,
            CarritoMariaDBService carrito, BigDecimal total) {

        super(padre, "SuperPollo - Cobro de venta", true);

        this.carrito = carrito;
        this.total = total;

        setSize(850, 450);
        setMinimumSize(new Dimension(700, 400));
        setLocationRelativeTo(padre);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        crearContenido();
    }

    private void crearContenido() {

        JLabel titulo = new JLabel(
                "Pollería \"Super pollos\"",
                SwingConstants.CENTER);

        titulo.setOpaque(true);
        titulo.setBackground(AZUL);
        titulo.setPreferredSize(new Dimension(0, 65));
        titulo.setFont(new Font("Arial", Font.BOLD, 24));

        add(titulo, BorderLayout.NORTH);

        JPanel contenido = new JPanel(new BorderLayout(10, 10));

        contenido.setBackground(GRIS);
        contenido.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel panelTotal = new JPanel(new BorderLayout());

        panelTotal.setBackground(Color.WHITE);
        panelTotal.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitulo = new JLabel("Cobro de venta");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));

        JLabel lblTotal = new JLabel(
                "Total a pagar: $" + total.setScale(2));

        lblTotal.setFont(new Font("Arial", Font.BOLD, 28));

        panelTotal.add(lblTitulo, BorderLayout.WEST);
        panelTotal.add(lblTotal, BorderLayout.EAST);

        contenido.add(panelTotal, BorderLayout.NORTH);

        JPanel pago = new JPanel(new GridLayout(3, 1, 10, 10));

        pago.setBackground(GRIS);

        JLabel metodo = new JLabel("Metodo de pago: Efectivo");

        metodo.setFont(new Font("Arial", Font.BOLD, 18));

        txtEfectivo.setFont(new Font("Arial", Font.PLAIN, 24));

        txtEfectivo.setBorder(
                BorderFactory.createTitledBorder("Efectivo recibido"));

        lblCambio.setFont(new Font("Arial", Font.BOLD, 24));
        lblCambio.setForeground(VERDE);

        lblCambio.setBorder(
                BorderFactory.createTitledBorder("Cambio a entregar"));

        pago.add(metodo);
        pago.add(txtEfectivo);
        pago.add(lblCambio);

        contenido.add(pago, BorderLayout.CENTER);

        JPanel botones = new JPanel(new GridLayout(1, 3, 10, 10));

        botones.setBackground(GRIS);

        JButton cancelar = crearBoton("Cancelar", Color.GRAY);
        JButton limpiar = crearBoton("Limpiar", NARANJA);

        cancelar.addActionListener(e -> dispose());

        limpiar.addActionListener(
                e -> txtEfectivo.setText(""));

        btnConfirmar.setEnabled(false);

        btnConfirmar.addActionListener(
                e -> confirmarPago());

        botones.add(cancelar);
        botones.add(limpiar);
        botones.add(btnConfirmar);

        contenido.add(botones, BorderLayout.SOUTH);

        add(contenido, BorderLayout.CENTER);

        txtEfectivo.getDocument().addDocumentListener(
                new DocumentListener() {

                    public void insertUpdate(DocumentEvent e) {
                        calcularCambio();
                    }

                    public void removeUpdate(DocumentEvent e) {
                        calcularCambio();
                    }

                    public void changedUpdate(DocumentEvent e) {
                        calcularCambio();
                    }
                });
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

    private void calcularCambio() {

        btnConfirmar.setEnabled(false);

        try {

            BigDecimal efectivo = new BigDecimal(
                    txtEfectivo.getText().trim()).setScale(2);

            BigDecimal cambio = efectivo.subtract(total);

            if (efectivo.signum() <= 0 || cambio.signum() < 0) {

                lblCambio.setText(
                        "Efectivo insuficiente o no valido");

                lblCambio.setForeground(Color.RED);

            } else {

                lblCambio.setText("$" + cambio.setScale(2));
                lblCambio.setForeground(VERDE);

                btnConfirmar.setEnabled(true);
            }

        } catch (IllegalArgumentException | ArithmeticException e) {

            lblCambio.setText("$0.00");
            lblCambio.setForeground(VERDE);
        }
    }

    private void confirmarPago() {

        btnConfirmar.setEnabled(false);

        try {

            BigDecimal efectivo = new BigDecimal(
                    txtEfectivo.getText().trim()).setScale(2);

            ventaConfirmada = carrito.cobrar(efectivo);

            JOptionPane.showMessageDialog(
                    this, "Venta registrada correctamente");

            dispose();

        } catch (IllegalArgumentException |
                ArithmeticException | SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Error al registrar la venta",
                    JOptionPane.ERROR_MESSAGE);

            calcularCambio();
        }
    }

    public Venta getVentaConfirmada() {
        return ventaConfirmada;
    }
}