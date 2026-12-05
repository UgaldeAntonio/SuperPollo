package com.superpollo.servicio;

import com.superpollo.modelo.Combo;
import com.superpollo.modelo.ComboDetalle;
import com.superpollo.modelo.Permiso;
import com.superpollo.modelo.ProductoBasico;
import com.superpollo.repositorio.ComboRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Reglas de negocio para registrar y actualizar combos (HU-09).
 * Solo el Administrador puede modificarlos; el empleado los usa
 * desde la pantalla de ventas.
 */
public class ComboService {

    private final ComboRepository repositorio = new ComboRepository();

    public List<Combo> listar() throws SQLException {
        return repositorio.listar();
    }

    public List<ProductoBasico> listarProductos() throws SQLException {
        return repositorio.listarProductosActivos();
    }

    public int registrar(Combo combo) throws SQLException {

        exigirPermiso();
        validar(combo);

        combo.setId(0);
        return repositorio.insertar(combo);
    }

    public void actualizar(Combo combo) throws SQLException {

        exigirPermiso();

        if (combo.getId() <= 0) {
            throw new IllegalArgumentException("Combo no válido");
        }

        validar(combo);
        repositorio.actualizar(combo);
    }

    public void cambiarEstado(Combo combo, boolean activo)
            throws SQLException {

        exigirPermiso();
        repositorio.cambiarEstado(combo.getId(), activo);
    }

    /** CA1 de HU-09: combo con productos, cantidades y precio. */
    public void validar(Combo combo) throws SQLException {

        if (combo.getNombre() == null
                || combo.getNombre().isBlank()) {
            throw new IllegalArgumentException(
                "El nombre del combo es obligatorio"
            );
        }

        combo.setNombre(combo.getNombre().trim());

        if (combo.getNombre().length() > 100) {
            throw new IllegalArgumentException(
                "El nombre es demasiado largo (máximo 100)"
            );
        }

        if (combo.getPrecio() == null
                || combo.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "El precio debe ser mayor a cero"
            );
        }

        if (combo.getPrecio().scale() > 2
                && combo.getPrecio().stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                "El precio solo puede tener hasta 2 decimales"
            );
        }

        if (combo.getFechaInicio() != null && combo.getFechaFin() != null
                && combo.getFechaFin().isBefore(
                    combo.getFechaInicio())) {
            throw new IllegalArgumentException(
                "La fecha de fin no puede ser anterior a la de inicio"
            );
        }

        if (combo.getDetalles().isEmpty()) {
            throw new IllegalArgumentException(
                "El combo debe incluir al menos un producto"
            );
        }

        Set<Integer> usados = new HashSet<>();

        for (ComboDetalle detalle : combo.getDetalles()) {

            if (detalle.getCantidad() <= 0) {
                throw new IllegalArgumentException(
                    "Las cantidades deben ser mayores a cero"
                );
            }

            if (!usados.add(detalle.getIdProducto())) {
                throw new IllegalArgumentException(
                    "El producto \"" + detalle.getNombreProducto()
                    + "\" está repetido en el combo"
                );
            }
        }

        if (repositorio.existeNombre(
                combo.getNombre(), combo.getId())) {
            throw new IllegalArgumentException(
                "Ya existe un combo con ese nombre"
            );
        }
    }

    private void exigirPermiso() {
        Sesion.getInstancia()
            .exigirPermiso(Permiso.ADMINISTRAR_COMBOS);
    }
}
