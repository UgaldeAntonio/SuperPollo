package com.superpollo.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Venta {

    private int idVenta;
    private String folioTicket;
    private int idUsuario;
    private LocalDateTime fecha;
    private BigDecimal subtotal;
    private BigDecimal total;
    private String metodoPago;
    private BigDecimal efectivoRecibido;
    private BigDecimal cambio;
    private String estado;

    public Venta(int idUsuario, BigDecimal total,
                 BigDecimal efectivoRecibido) {

        this.idUsuario = idUsuario;
        this.folioTicket = UUID.randomUUID().toString();
        this.fecha = LocalDateTime.now();
        this.subtotal = total;
        this.total = total;
        this.metodoPago = "EFECTIVO";
        this.efectivoRecibido = efectivoRecibido;
        this.cambio = efectivoRecibido.subtract(total);
        this.estado = "COMPLETADA";
    }

    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        this.idVenta = idVenta;
    }

    public String getFolioTicket() {
        return folioTicket;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public BigDecimal getEfectivoRecibido() {
        return efectivoRecibido;
    }

    public BigDecimal getCambio() {
        return cambio;
    }

    public String getEstado() {
        return estado;
    }
}