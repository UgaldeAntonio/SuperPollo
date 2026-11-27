package com.superpollo;

import com.superpollo.modelo.ResumenVenta;
import com.superpollo.repositorio.ReporteVentaRepository;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;

public class PruebaReportes {

    public static void main(String[] args) throws Exception {

        ReporteVentaRepository repositorio =
            new ReporteVentaRepository();

        System.out.println("Todas las ventas");

        mostrarVentas(repositorio.listarVentas());

        System.out.println("\nVentas por fecha");

        LocalDate inicio = LocalDate.of(2026, 11, 26);
        LocalDate fin = LocalDate.of(2026, 11, 27);

        mostrarVentas(
            repositorio.listarVentasPorFecha(inicio, fin)
        );
    }

    private static void mostrarVentas(List<ResumenVenta> ventas) {

        BigDecimal ingresos = BigDecimal.ZERO;

        for (ResumenVenta venta : ventas) {

            System.out.println(
                "Venta: " + venta.getIdVenta()
                + " | Fecha: " + venta.getFecha()
                + " | Total: $" + venta.getTotal()
                + " | Estado: " + venta.getEstado()
            );

            if ("COMPLETADA".equals(venta.getEstado())) {
                ingresos = ingresos.add(venta.getTotal());
            }
        }

        System.out.println("Cantidad de registros: " + ventas.size());

        System.out.println("Ingresos totales: $" + ingresos);
    }
}