package com.superpollo.servicio;

import com.superpollo.modelo.Venta;
import com.superpollo.modelo.DetalleVenta;
import com.superpollo.repositorio.VentaRepository;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class VentaService {

    private final VentaRepository repositorio =
        new VentaRepository();
    

    public Venta confirmarVenta(int idUsuario,
                                 CarritoService carrito,
                                 BigDecimal efectivoRecibido)
            throws SQLException {

        if (idUsuario <= 0) {
            throw new IllegalArgumentException(
                "Usuario no válido"
            );
        }

        if (carrito == null || carrito.estaVacio()) {
            throw new IllegalArgumentException(
                "El carrito está vacío"
            );
        }

        if (efectivoRecibido == null
                || efectivoRecibido.signum() <= 0) {
            throw new IllegalArgumentException(
                "El efectivo recibido no es válido"
            );
        }

        List<DetalleVenta> detalles = carrito.getDetalles();

        BigDecimal total = BigDecimal.ZERO;

        for (DetalleVenta detalle : detalles) {
            total = total.add(detalle.getSubtotal());
        }

        if (efectivoRecibido.compareTo(total) < 0) {
            throw new IllegalArgumentException(
                "Efectivo insuficiente"
            );
        }

        Venta venta = new Venta(
            idUsuario, total, efectivoRecibido
        );

        repositorio.guardarVenta(venta, detalles);

        carrito.vaciarCarrito();

        return venta;
    }
}