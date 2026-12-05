package com.superpollo.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Venta {

    private int idVenta;
    private String folioTicket;
    private int idUsuario;
    private int idCaja;
    private int idReserva;
    private LocalDateTime fecha;
    private BigDecimal total;
    private BigDecimal efectivoRecibido;

    public Venta(int idUsuario, BigDecimal total,
            BigDecimal efectivoRecibido) {

        this.idUsuario = idUsuario;
        this.folioTicket = UUID.randomUUID().toString();
        this.fecha = LocalDateTime.now();
        this.total = total;
        this.efectivoRecibido = efectivoRecibido;
    }

    public Venta(int idUsuario, int idCaja, int idReserva,
            BigDecimal total, BigDecimal efectivoRecibido) {

        this(idUsuario, total, efectivoRecibido);

        this.idCaja = idCaja;
        this.idReserva = idReserva;
    }

    public Venta(int idVenta, String folioTicket,
            int idUsuario, int idCaja, int idReserva,
            LocalDateTime fecha, BigDecimal total,
            BigDecimal efectivoRecibido) {

        this.idVenta = idVenta;
        this.folioTicket = folioTicket;
        this.idUsuario = idUsuario;
        this.idCaja = idCaja;
        this.idReserva = idReserva;
        this.fecha = fecha;
        this.total = total;
        this.efectivoRecibido = efectivoRecibido;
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

    public int getIdCaja() {
        return idCaja;
    }

    public int getIdReserva() {
        return idReserva;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public BigDecimal getSubtotal() {
        return total;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getMetodoPago() {
        return "EFECTIVO";
    }

    public BigDecimal getEfectivoRecibido() {
        return efectivoRecibido;
    }

    public BigDecimal getCambio() {
        return efectivoRecibido.subtract(total);
    }

    public String getEstado() {
        return "COMPLETADA";
    }
}