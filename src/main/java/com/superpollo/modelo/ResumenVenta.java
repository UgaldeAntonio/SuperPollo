package com.superpollo.modelo;

import java.math.BigDecimal;

public class ResumenVenta {

    private final int idVenta;
    private final String folio;
    private final String fecha;
    private final BigDecimal total;
    private final String estado;
    private final int idCaja;
    private final int idUsuario;

    public ResumenVenta(int idVenta, String folio,
            String fecha, BigDecimal total, String estado) {

        this(idVenta, folio, fecha, total, estado, 0, 0);
    }

    public ResumenVenta(int idVenta, String folio,
            String fecha, BigDecimal total, String estado,
            int idCaja, int idUsuario) {

        this.idVenta = idVenta;
        this.folio = folio;
        this.fecha = fecha;
        this.total = total;
        this.estado = estado;
        this.idCaja = idCaja;
        this.idUsuario = idUsuario;
    }

    public int getIdVenta() {
        return idVenta;
    }

    public String getFolio() {
        return folio;
    }

    public String getFecha() {
        return fecha;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getEstado() {
        return estado;
    }

    public int getIdCaja() {
        return idCaja;
    }

    public int getIdUsuario() {
        return idUsuario;
    }
}