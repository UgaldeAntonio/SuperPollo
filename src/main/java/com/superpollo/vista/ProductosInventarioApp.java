
package com.superpollo.vista;

import javax.swing.*;
import java.awt.*;

public class ProductosInventarioApp extends JFrame {

    private static final Color AZUL =
            new Color(131, 200, 235);

    public ProductosInventarioApp() {

        setTitle("SuperPollo - Productos e inventario");
        setSize(650, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout(15, 15));

        crearEncabezado();
        crearMenu();
        crearPie();
    }

    private void crearEncabezado() {

        JPanel encabezado = new JPanel(new BorderLayout());

        encabezado.setBackground(AZUL);
        encabezado.setPreferredSize(new Dimension(0, 100));

        JLabel titulo = new JLabel(
                "SUPERPOLLO",
                SwingConstants.CENTER
        );

        titulo.setFont(new Font("Arial", Font.BOLD, 30));

        JLabel subtitulo = new JLabel(
                "Administración de productos e inventario",
                SwingConstants.CENTER
        );

        subtitulo.setFont(new Font("Arial", Font.PLAIN, 15));

        encabezado.add(titulo, BorderLayout.CENTER);
        encabezado.add(subtitulo, BorderLayout.SOUTH);

        add(encabezado, BorderLayout.NORTH);
    }

    private void crearMenu() {

        JPanel menu = new JPanel(
                new GridLayout(1, 2, 20, 20)
        );

        menu.setBorder(
                BorderFactory.createEmptyBorder(35, 35, 35, 35)
        );

        JButton btnProductos = new JButton(
                "ADMINISTRAR PRODUCTOS"
        );

        JButton btnInventario = new JButton(
                "CONTROL DE INVENTARIO"
        );

        btnProductos.setFont(
                new Font("Arial", Font.BOLD, 15)
        );

        btnInventario.setFont(
                new Font("Arial", Font.BOLD, 15)
        );

        btnProductos.addActionListener(e -> {

            VentanaProductos ventana =
                    new VentanaProductos();

            ventana.setVisible(true);
        });

        btnInventario.addActionListener(e -> {

            VentanaInventario ventana =
                    new VentanaInventario();

            ventana.setVisible(true);
        });

        menu.add(btnProductos);
        menu.add(btnInventario);

        add(menu, BorderLayout.CENTER);
    }

    private void crearPie() {

        JLabel pie = new JLabel(
                "Módulo de productos e inventario",
                SwingConstants.CENTER
        );

        pie.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 15, 10)
        );

        add(pie, BorderLayout.SOUTH);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            ProductosInventarioApp aplicacion =
                    new ProductosInventarioApp();

            aplicacion.setVisible(true);
        });
    }
}
