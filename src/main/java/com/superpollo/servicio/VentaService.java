package com.superpollo.servicio;

import com.superpollo.modelo.Venta;
import com.superpollo.modelo.DetalleVenta;
import com.superpollo.repositorio.VentaRepository;
import com.superpollo.repositorio.VentaMariaDBRepository;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class VentaService {

    private final VentaRepository repositorio =
            new VentaRepository();

    private final VentaMariaDBRepository repositorioMariaDB =
            new VentaMariaDBRepository();

    public Venta confirmarVenta(int idReserva, int idCaja,
            int idUsuario, BigDecimal efectivoRecibido)
            throws SQLException {

        if (idReserva <= 0 || idCaja <= 0 || idUsuario <= 0) {

            throw new IllegalArgumentException(
                    "Los datos de la reserva no son validos");
        }

        if (efectivoRecibido == null
                || efectivoRecibido.signum() <= 0) {

            throw new IllegalArgumentException(
                    "El efectivo recibido no es valido");
        }

        return repositorioMariaDB.confirmarVenta(
                idReserva, idCaja, idUsuario,
                efectivoRecibido);
    }

    // Metodo anterior para mantener la compatibilidad
    public Venta confirmarVenta(int idUsuario,
            CarritoService carrito,
            BigDecimal efectivoRecibido)
            throws SQLException {

        if (idUsuario <= 0) {

            throw new IllegalArgumentException(
                    "Usuario no valido");
        }

        if (carrito == null || carrito.estaVacio()) {

            throw new IllegalArgumentException(
                    "El carrito esta vacio");
        }

        if (efectivoRecibido == null
                || efectivoRecibido.signum() <= 0) {

            throw new IllegalArgumentException(
                    "El efectivo recibido no es valido");
        }

        List<DetalleVenta> detalles = carrito.getDetalles();

        BigDecimal total = BigDecimal.ZERO;

        for (DetalleVenta detalle : detalles) {

            total = total.add(detalle.getSubtotal());
        }

        if (efectivoRecibido.compareTo(total) < 0) {

            throw new IllegalArgumentException(
                    "Efectivo insuficiente");
        }

        Venta venta = new Venta(
                idUsuario, total, efectivoRecibido);

        repositorio.guardarVenta(venta, detalles);

        carrito.vaciarCarrito();

        return venta;
    }
}