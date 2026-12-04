package com.superpollo.servicio;

import com.superpollo.configuracion.ConexionMariaDB;
import com.superpollo.modelo.ArticuloVenta;
import com.superpollo.modelo.DetalleReserva;
import com.superpollo.modelo.Venta;
import com.superpollo.repositorio.ReservaRepository;
import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

public class CarritoMariaDBService {

    private final int idCaja;
    private final int idUsuario;
    private final ReservaRepository repositorio = new ReservaRepository();
    private final VentaService ventas = new VentaService();

    private int idReserva;

    public CarritoMariaDBService(int idCaja, int idUsuario) {

        if (idCaja <= 0 || idUsuario <= 0) {
            throw new IllegalArgumentException("Caja o usuario no valido");
        }

        this.idCaja = idCaja;
        this.idUsuario = idUsuario;
    }

    public boolean tieneReserva() {
        return idReserva != 0;
    }

    private boolean vigente() throws SQLException {

        if (idReserva == 0) {
            return false;
        }

        String sql = """
                SELECT id_reserva FROM reservas
                WHERE id_reserva = ?
                    AND id_caja = ?
                    AND id_usuario = ?
                    AND estado = 'ACTIVA'
                    AND fecha_expiracion > NOW()
                """;

        try (Connection con = ConexionMariaDB.conectar();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idReserva);
            ps.setInt(2, idCaja);
            ps.setInt(3, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<DetalleReserva> consultar() throws SQLException {

        if (idReserva == 0) {
            return List.of();
        }

        if (!vigente()) {
            idReserva = 0;
            return List.of();
        }

        return repositorio.consultarCarrito(
                idReserva, idCaja, idUsuario);
    }

    private void renovar() throws SQLException {

        if (!vigente()) {
            throw new SQLException("La nota ya no esta vigente");
        }

        repositorio.renovarReserva(
                idReserva, idCaja, idUsuario);
    }

    public void agregar(ArticuloVenta articulo, int cantidad)
            throws SQLException {

        if (cantidad <= 0) {
            throw new IllegalArgumentException("Cantidad no valida");
        }

        if (idReserva != 0 && !vigente()) {

            idReserva = 0;

            throw new SQLException(
                    "La nota expiro. Agrega nuevamente los articulos");
        }

        if (idReserva == 0) {

            idReserva = repositorio.crearReserva(
                    idCaja, idUsuario);

        } else {

            renovar();
        }

        if (articulo.esCombo()) {

            repositorio.reservarCombo(
                    idReserva, idCaja, idUsuario,
                    articulo.getId(), cantidad);

        } else {

            repositorio.reservarProducto(
                    idReserva, idCaja, idUsuario,
                    articulo.getId(), cantidad);
        }
    }

    public void eliminar(int idDetalle) throws SQLException {

        renovar();

        repositorio.eliminarDetalle(
                idReserva, idCaja, idUsuario, idDetalle);
    }

    public void modificar(int idDetalle, int cantidad)
            throws SQLException {

        renovar();

        repositorio.modificarCantidad(
                idReserva, idCaja, idUsuario,
                idDetalle, cantidad);
    }

    public void cancelar() throws SQLException {

        if (idReserva == 0) {
            return;
        }

        if (vigente()) {

            repositorio.cancelarReserva(
                    idReserva, idCaja, idUsuario);
        }

        idReserva = 0;
    }

    public BigDecimal prepararCobro() throws SQLException {

        renovar();

        List<DetalleReserva> detalles = consultar();

        if (detalles.isEmpty()) {
            throw new SQLException("El carrito esta vacio");
        }

        return detalles.stream()
                .map(DetalleReserva::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Venta cobrar(BigDecimal efectivo)
            throws SQLException {

        if (idReserva == 0) {
            throw new SQLException("No hay nota vigente");
        }

        Venta venta = ventas.confirmarVenta(
                idReserva, idCaja, idUsuario, efectivo);

        idReserva = 0;

        return venta;
    }
}