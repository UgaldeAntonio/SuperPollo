package com.superpollo.vista;

import com.superpollo.modelo.ComboDetalle;
import com.superpollo.servicio.ComboService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Ventana pequena para elegir los "Productos incluidos" de un combo
 * desde el formulario rapido de VentanaCombos.
 */
public class DialogoProductos extends JDialog {

    private static final Color VERDE = new Color(54, 143, 77);
    private static final Color NARANJA = new Color(244, 119, 32);

    private final PanelProductosCombo panel;
    private List<ComboDetalle> resultado;

    public DialogoProductos(Frame padre, ComboService servicio,
                            List<ComboDetalle> iniciales) {

        super(padre, "Productos incluidos", true);

        this.resultado = iniciales;
        this.panel = new PanelProductosCombo(servicio, iniciales);

        setSize(520, 420);
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout(10, 10));

        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
        add(panel, BorderLayout.CENTER);

        JButton btnAceptar = new JButton("Aceptar");
        btnAceptar.setBackground(VERDE);
        btnAceptar.setForeground(Color.WHITE);
        btnAceptar.setFocusPainted(false);
        btnAceptar.addActionListener(e -> {
            resultado = panel.getDetalles();
            dispose();
        });

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setBackground(NARANJA);
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setFocusPainted(false);
        btnCancelar.addActionListener(e -> dispose());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        botones.add(btnCancelar);
        botones.add(btnAceptar);
        add(botones, BorderLayout.SOUTH);
    }

    /** Lista elegida (o la inicial si se cancelo). */
    public List<ComboDetalle> getResultado() {
        return resultado;
    }
}
