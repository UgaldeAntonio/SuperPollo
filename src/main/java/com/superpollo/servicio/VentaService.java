package com.superpollo.servicio;

import com.superpollo.modelo.Venta;
import com.superpollo.repositorio.VentaMariaDBRepository;
import java.math.BigDecimal;
import java.sql.SQLException;

public class VentaService {

    private final VentaMariaDBRepository repositorio =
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

        return repositorio.confirmarVenta(
                idReserva, idCaja, idUsuario,
                efectivoRecibido);
    }
}