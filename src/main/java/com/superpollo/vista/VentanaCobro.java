package com.superpollo.vista;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

public class VentanaCobro extends JDialog {

    // Colores del sistema
    private static final Color AZUL = new Color(131, 200, 235);
    private static final Color GRIS = new Color(230, 230, 230);
    private static final Color VERDE = new Color(54, 143, 77);
    private static final Color NARANJA = new Color(244, 119, 32);
    private static final Color MORADO = new Color(120, 75, 176);

    private final BigDecimal total;

    public VentanaCobro(JFrame padre, BigDecimal total) {

        super(padre, "SuperPollo - Cobro de venta", true);

        this.total = total;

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

        JPanel contenido = new JPanel(new BorderLayout());

        contenido.setBackground(GRIS);

        contenido.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        add(contenido, BorderLayout.CENTER);
    }
}