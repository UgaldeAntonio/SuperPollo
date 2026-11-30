package com.superpollo.vista;

import javax.swing.*;
import java.awt.*;
import java.awt.print.PrinterException;

public class VentanaTicket extends JDialog {

    private static final Color AZUL = new Color(131, 200, 235);
    private static final Color GRIS = new Color(230, 230, 230);
    private static final Color VERDE = new Color(54, 143, 77);

    private final String ticket;

    private JTextArea txtTicket;

    public VentanaTicket(JFrame padre, String ticket) {

        super(padre, "SuperPollo - Ticket de compra", true);

        this.ticket = ticket;

        setSize(500, 650);
        setMinimumSize(new Dimension(450, 500));
        setLocationRelativeTo(padre);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        crearEncabezado();
        crearContenido();
        crearPanelBotones();
    }

    private void crearEncabezado() {

        JPanel encabezado = new JPanel(new BorderLayout());

        encabezado.setBackground(AZUL);
        encabezado.setPreferredSize(new Dimension(0, 65));

        JLabel titulo = new JLabel(
            "Ticket de compra",
            SwingConstants.CENTER
        );

        titulo.setFont(new Font("Arial", Font.BOLD, 24));

        encabezado.add(titulo, BorderLayout.CENTER);

        add(encabezado, BorderLayout.NORTH);
    }
    private void crearContenido() {

        JPanel contenido = new JPanel(new BorderLayout());

        contenido.setBackground(GRIS);

        contenido.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        txtTicket = new JTextArea(ticket);

        txtTicket.setFont(new Font("Monospaced", Font.PLAIN, 14));

        txtTicket.setEditable(false);

        txtTicket.setBackground(Color.WHITE);

        txtTicket.setLineWrap(true);

        txtTicket.setWrapStyleWord(false);

        txtTicket.setCaretPosition(0);

        txtTicket.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JScrollPane scroll = new JScrollPane(txtTicket);

        contenido.add(scroll, BorderLayout.CENTER);

        add(contenido, BorderLayout.CENTER);
    }

    private void crearPanelBotones() {

        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 10));

        panel.setBackground(GRIS);

        panel.setBorder(
            BorderFactory.createEmptyBorder(0, 15, 15, 15)
        );

        JButton btnCerrar = crearBoton("Cerrar", Color.GRAY);

        JButton btnImprimir = crearBoton("Imprimir", VERDE);

        btnCerrar.addActionListener(e -> dispose());

        btnImprimir.addActionListener(e -> imprimirTicket());

        panel.add(btnCerrar);
        panel.add(btnImprimir);

        add(panel, BorderLayout.SOUTH);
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

    private void imprimirTicket() {

        try {

            txtTicket.print();

        } catch (PrinterException e) {

            JOptionPane.showMessageDialog(
                this,
                "No se pudo imprimir el ticket",
                "Error de impresion",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}