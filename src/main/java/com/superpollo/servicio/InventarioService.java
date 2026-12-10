
package com.superpollo.servicio;

import com.superpollo.modelo.Inventario;
import com.superpollo.modelo.MovimientoInventario;
import com.superpollo.repositorio.InventarioRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class InventarioService {

    private final InventarioRepository repositorio =
            new InventarioRepository();

    public Optional<Inventario> consultarInventario(
            int idProducto) throws SQLException {

        validarIdProducto(idProducto);

        return repositorio.buscarPorProducto(idProducto);
    }

    public List<Inventario> listarInventario()
            throws SQLException {

        return repositorio.listarTodos();
    }

    public List<Inventario> consultarStockBajo()
            throws SQLException {

        return repositorio.listarBajoMinimo();
    }

    public void registrarEntrada(
            int idProducto,
            int cantidad,
            int idUsuario,
            String observaciones) throws SQLException {

        validarMovimiento(idProducto, cantidad, idUsuario);

        repositorio.registrarEntrada(
                idProducto,
                cantidad,
                idUsuario,
                observaciones
        );
    }

    public void registrarSalida(
            int idProducto,
            int cantidad,
            int idUsuario,
            String observaciones) throws SQLException {

        validarMovimiento(idProducto, cantidad, idUsuario);

        repositorio.registrarSalida(
                idProducto,
                cantidad,
                idUsuario,
                observaciones
        );
    }

    public boolean actualizarStockMinimo(
            int idProducto,
            int nuevoMinimo) throws SQLException {

        validarIdProducto(idProducto);

        if (nuevoMinimo < 0) {
            throw new IllegalArgumentException(
                    "El stock mínimo no puede ser negativo."
            );
        }

        return repositorio.actualizarStockMinimo(
                idProducto,
                nuevoMinimo
        );
    }

    public List<MovimientoInventario> consultarMovimientos(
            int idProducto) throws SQLException {

        validarIdProducto(idProducto);

        return repositorio.listarMovimientos(idProducto);
    }

    private void validarIdProducto(int idProducto) {

        if (idProducto <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del producto no es válido."
            );
        }
    }

    private void validarMovimiento(
            int idProducto,
            int cantidad,
            int idUsuario) {

        validarIdProducto(idProducto);

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero."
            );
        }

        if (idUsuario <= 0) {
            throw new IllegalArgumentException(
                    "El usuario no es válido."
            );
        }
    }
}
