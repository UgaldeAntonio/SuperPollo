package com.superpollo.modelo;

import java.math.BigDecimal;

public class Producto {

    private int idProducto;
    private int idCategoria;
    private String codigoBarras;
    private String nombre;
    private String descripcion;
    private BigDecimal precioUnitario;
    private boolean activo;

    public Producto() {
        this.precioUnitario = BigDecimal.ZERO;
        this.activo = true;
    }

    public Producto(int idProducto, int idCategoria,
                    String codigoBarras, String nombre,
                    String descripcion, BigDecimal precioUnitario,
                    boolean activo) {

        this.idProducto = idProducto;
        this.idCategoria = idCategoria;
        this.codigoBarras = codigoBarras;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioUnitario = precioUnitario;
        this.activo = activo;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(String codigoBarras) {
        this.codigoBarras = codigoBarras;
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

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}