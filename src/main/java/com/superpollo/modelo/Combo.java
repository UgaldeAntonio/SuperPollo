package com.superpollo.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Combo {

    private int id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private LocalDate fechaInicio;   // opcional
    private LocalDate fechaFin;      // opcional (null = permanente)
    private boolean activo;
    private List<ComboDetalle> detalles = new ArrayList<>();

    public Combo() {
        this.activo = true;
    }

    public Combo(int id, String nombre, String descripcion,
                 BigDecimal precio, LocalDate fechaInicio,
                 LocalDate fechaFin, boolean activo) {

        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.activo = activo;
    }

    /** Indica si el combo se puede vender en la fecha dada. */
    public boolean estaVigente(LocalDate hoy) {

        if (!activo) {
            return false;
        }

        if (fechaInicio != null && hoy.isBefore(fechaInicio)) {
            return false;
        }

        return fechaFin == null || !hoy.isAfter(fechaFin);
    }

    /** Texto como "2 x Pollo frito, 2 x Helado". */
    public String getContenido() {
        return detalles.stream()
            .map(ComboDetalle::toString)
            .collect(Collectors.joining(", "));
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public List<ComboDetalle> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<ComboDetalle> detalles) {
        this.detalles = new ArrayList<>(detalles);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
