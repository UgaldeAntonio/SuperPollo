package com.superpollo;

import com.superpollo.configuracion.DatosIniciales;
import com.superpollo.configuracion.InicializadorMariaDB;
import com.superpollo.modelo.Combo;
import com.superpollo.modelo.ComboDetalle;
import com.superpollo.modelo.ProductoBasico;
import com.superpollo.servicio.AutenticacionService;
import com.superpollo.servicio.ComboService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Prueba del registro y actualizacion de combos (HU-09) en MariaDB.
 * Requiere productos en la base: cargar antes datos_prueba_mariadb.sql.
 */
public class PruebaCombosMariaDB {

    public static void main(String[] args) throws Exception {

        InicializadorMariaDB.inicializar();
        DatosIniciales.sembrar();

        AutenticacionService auth = new AutenticacionService();
        ComboService servicio = new ComboService();

        // Un cajero NO puede registrar combos
        auth.iniciarSesion("cajero", "Cajero123");

        try {
            servicio.registrar(new Combo());
            System.out.println("ERROR: el cajero registro un combo");

        } catch (SecurityException e) {
            System.out.println("Bloqueado correctamente: "
                + e.getMessage());
        }

        auth.cerrarSesion();

        // El administrador si
        auth.iniciarSesion("admin", "Admin123");

        List<ProductoBasico> productos = servicio.listarProductos();
        System.out.println("Productos disponibles: " + productos);

        if (productos.size() < 2) {
            System.out.println("Faltan productos: carga primero "
                + "datos_prueba_mariadb.sql");
            return;
        }

        Combo combo = new Combo();
        combo.setNombre("Combo prueba " + System.currentTimeMillis());
        combo.setDescripcion("Creado desde PruebaCombosMariaDB");
        combo.setPrecio(new BigDecimal("145.50"));
        combo.setFechaInicio(LocalDate.now());
        combo.setDetalles(List.of(
            new ComboDetalle(
                productos.get(0).id(), productos.get(0).nombre(), 2),
            new ComboDetalle(
                productos.get(1).id(), productos.get(1).nombre(), 1)
        ));

        int id = servicio.registrar(combo);
        System.out.println("Combo registrado con ID " + id);

        // Actualizacion (CA2): cambia precio y composicion
        combo.setPrecio(new BigDecimal("150.00"));
        combo.setDetalles(List.of(
            new ComboDetalle(
                productos.get(0).id(), productos.get(0).nombre(), 3)
        ));
        servicio.actualizar(combo);

        for (Combo c : servicio.listar()) {
            System.out.println(c.getId() + " | " + c.getNombre()
                + " | $" + c.getPrecio() + " | " + c.getContenido()
                + " | " + (c.isActivo() ? "Activo" : "Inactivo"));
        }

        // Validacion: combo sin productos
        try {
            Combo vacio = new Combo();
            vacio.setNombre("Vacio");
            vacio.setPrecio(BigDecimal.TEN);
            servicio.registrar(vacio);
            System.out.println("ERROR: acepto un combo sin productos");

        } catch (IllegalArgumentException e) {
            System.out.println("Validacion correcta: " + e.getMessage());
        }

        servicio.cambiarEstado(combo, false);
        System.out.println("Combo " + id + " desactivado");

        servicio.cambiarEstado(combo, true);
        System.out.println("Combo " + id + " activado en caja");

        auth.cerrarSesion();
    }
}
