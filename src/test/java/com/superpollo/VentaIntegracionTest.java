package com.superpollo;

import com.superpollo.configuracion.ConexionSQLite;
import com.superpollo.configuracion.InicializadorBD;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.superpollo.modelo.Venta;
import com.superpollo.servicio.CarritoService;
import com.superpollo.servicio.VentaService;
import java.math.BigDecimal;
import java.sql.SQLException;

import com.superpollo.modelo.ResumenVenta;
import com.superpollo.repositorio.ReporteVentaRepository;
import java.time.LocalDate;
import java.util.List;
import com.superpollo.servicio.TicketService;

import com.superpollo.modelo.ArticuloVenta;
import com.superpollo.repositorio.CatalogoVentaRepository;

public class VentaIntegracionTest {

    @TempDir
    Path carpetaTemporal;

    private Path archivoBD;
    private String urlAnterior;

    @BeforeEach
    void prepararBaseDatos() throws Exception {

        archivoBD = carpetaTemporal.resolve("superpollo_test.db");

        urlAnterior = System.getProperty("superpollo.db.url");

        System.setProperty(
            "superpollo.db.url",
            "jdbc:sqlite:" + archivoBD.toAbsolutePath()
        );

        InicializadorBD.inicializar();
        CargarDatosPrueba.cargarDatos();
    }

    @AfterEach
    void restaurarConexion() {

        if (urlAnterior == null) {
            System.clearProperty("superpollo.db.url");
        } else {
            System.setProperty("superpollo.db.url", urlAnterior);
        }
    }

    @Test
    void crearBaseDatosTemporal() {

        assertTrue(Files.exists(archivoBD));
    }

    private int consultarStock(int idProducto) throws Exception {

        String sql = """
            SELECT stock_actual FROM productos
            WHERE id_producto = ?
            """;

        try (Connection con = ConexionSQLite.conectar();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idProducto);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("stock_actual");
                }
            }
        }

        throw new IllegalArgumentException("Producto no encontrado");
    }

    @Test
    void comprobarExistenciasIniciales() throws Exception {

        assertEquals(50, consultarStock(1));

        assertEquals(40, consultarStock(2));

        assertEquals(30, consultarStock(3));
    }

    @Test
    void registrarVentaCorrectamente() throws Exception {

        CarritoService carrito = new CarritoService();

        VentaService servicio = new VentaService();

        carrito.agregarProducto(
            1, 2, new BigDecimal("85.00")
        );

        carrito.agregarCombo(
            1, 1, new BigDecimal("250.00")
        );

        Venta venta = servicio.confirmarVenta(
            1, carrito, new BigDecimal("500.00")
        );

        assertTrue(venta.getIdVenta() > 0);

        assertEquals(
            new BigDecimal("420.00"), venta.getTotal()
        );

        assertEquals(
            new BigDecimal("80.00"), venta.getCambio()
        );

        assertEquals("COMPLETADA", venta.getEstado());

        assertTrue(carrito.estaVacio());
    }

    private int contarRegistros(String tabla) throws Exception {

        String sql = "SELECT COUNT(*) FROM " + tabla;

        try (Connection con = ConexionSQLite.conectar();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {

            rs.next();

            return rs.getInt(1);
        }
    }

    @Test
    void comprobarRegistrosDeVenta() throws Exception {

        CarritoService carrito = new CarritoService();

        VentaService servicio = new VentaService();

        carrito.agregarProducto(
            1, 2, new BigDecimal("85.00")
        );

        carrito.agregarCombo(
            1, 1, new BigDecimal("250.00")
        );

        servicio.confirmarVenta(
            1, carrito, new BigDecimal("500.00")
        );

        assertEquals(1, contarRegistros("ventas"));

        assertEquals(2, contarRegistros("detalle_ventas"));

        assertEquals(3, contarRegistros("movimientos_inventario"));
    }

    @Test
    void descontarExistenciasCorrectamente() throws Exception {

        CarritoService carrito = new CarritoService();

        VentaService servicio = new VentaService();

        carrito.agregarProducto(
            1, 2, new BigDecimal("85.00")
        );

        carrito.agregarCombo(
            1, 1, new BigDecimal("250.00")
        );

        servicio.confirmarVenta(
            1, carrito, new BigDecimal("500.00")
        );

        assertEquals(46, consultarStock(1));

        assertEquals(38, consultarStock(2));

        assertEquals(28, consultarStock(3));
    }

    @Test
    void rechazarPagoInsuficiente() throws Exception {

        CarritoService carrito = new CarritoService();

        VentaService servicio = new VentaService();

        carrito.agregarProducto(
            1, 2, new BigDecimal("85.00")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> servicio.confirmarVenta(
                1, carrito, new BigDecimal("100.00")
            )
        );

        assertFalse(carrito.estaVacio());

        assertEquals(0, contarRegistros("ventas"));

        assertEquals(50, consultarStock(1));
    }

    @Test
    void rechazarCarritoVacio() throws Exception {

        CarritoService carrito = new CarritoService();

        VentaService servicio = new VentaService();

        assertThrows(
            IllegalArgumentException.class,
            () -> servicio.confirmarVenta(
                1, carrito, new BigDecimal("500.00")
            )
        );

        assertEquals(0, contarRegistros("ventas"));

        assertEquals(0, contarRegistros("detalle_ventas"));

        assertEquals(0, contarRegistros("movimientos_inventario"));
    }

    @Test
    void comprobarRollback() throws Exception {

        CarritoService carrito = new CarritoService();

        VentaService servicio = new VentaService();

        carrito.agregarProducto(
            1, 2, new BigDecimal("85.00")
        );

        carrito.agregarProducto(
            3, 100, new BigDecimal("30.00")
        );

        assertThrows(
            SQLException.class,
            () -> servicio.confirmarVenta(
                1, carrito, new BigDecimal("4000.00")
            )
        );

        assertEquals(0, contarRegistros("ventas"));

        assertEquals(0, contarRegistros("detalle_ventas"));

        assertEquals(0, contarRegistros("movimientos_inventario"));

        assertEquals(50, consultarStock(1));

        assertEquals(40, consultarStock(2));

        assertEquals(30, consultarStock(3));

        assertEquals(2, carrito.getDetalles().size());
    }

    @Test
    void consultarReporteDeVentas() throws Exception {

        CarritoService carrito = new CarritoService();

        VentaService servicio = new VentaService();

        ReporteVentaRepository repositorio =
            new ReporteVentaRepository();

        carrito.agregarProducto(
            1, 2, new BigDecimal("85.00")
        );

        servicio.confirmarVenta(
            1, carrito, new BigDecimal("200.00")
        );

        List<ResumenVenta> ventas = repositorio.listarVentas();

        assertEquals(1, ventas.size());

        assertEquals(
            new BigDecimal("170.00"),
            ventas.get(0).getTotal()
        );

        assertEquals(
            "COMPLETADA", ventas.get(0).getEstado()
        );
    }

    @Test
    void filtrarVentasPorFecha() throws Exception {

        CarritoService carrito = new CarritoService();

        VentaService servicio = new VentaService();

        ReporteVentaRepository repositorio =
            new ReporteVentaRepository();

        carrito.agregarProducto(
            2, 1, new BigDecimal("25.00")
        );

        servicio.confirmarVenta(
            1, carrito, new BigDecimal("50.00")
        );

        LocalDate hoy = LocalDate.now();

        assertEquals(
            1,
            repositorio.listarVentasPorFecha(hoy, hoy).size()
        );

        LocalDate ayer = hoy.minusDays(1);

        assertTrue(
            repositorio.listarVentasPorFecha(ayer, ayer).isEmpty()
        );
    }

    @Test
    void recuperarVentaAnterior() throws Exception {

        CarritoService carrito = new CarritoService();

        VentaService servicio = new VentaService();

        ReporteVentaRepository repositorio =
            new ReporteVentaRepository();

        carrito.agregarProducto(
            1, 2, new BigDecimal("85.00")
        );

        Venta original = servicio.confirmarVenta(
            1, carrito, new BigDecimal("200.00")
        );

        Venta recuperada = repositorio.buscarVentaPorId(
            original.getIdVenta()
        );

        assertNotNull(recuperada);

        assertEquals(
            original.getFolioTicket(),
            recuperada.getFolioTicket()
        );

        assertEquals(original.getFecha(), recuperada.getFecha());

        assertEquals(original.getTotal(), recuperada.getTotal());

        assertEquals(original.getCambio(), recuperada.getCambio());

        assertEquals(1, contarRegistros("ventas"));
    }

    @Test
    void generarTicketCorrectamente() throws Exception {

        CarritoService carrito = new CarritoService();

        VentaService servicio = new VentaService();

        TicketService ticketService = new TicketService();

        carrito.agregarProducto(
            1, 2, new BigDecimal("85.00")
        );

        carrito.agregarCombo(
            1, 1, new BigDecimal("250.00")
        );

        Venta venta = servicio.confirmarVenta(
            1, carrito, new BigDecimal("500.00")
        );

        String ticket = ticketService.generarTicket(venta);

        assertTrue(ticket.contains(venta.getFolioTicket()));

        assertTrue(ticket.contains("Pollo frito"));

        assertTrue(ticket.contains("Combo familiar"));

        assertTrue(ticket.contains("Total: $420.00"));

        assertTrue(ticket.contains("Efectivo recibido: $500.00"));

        assertTrue(ticket.contains("Cambio: $80.00"));

        assertEquals(1, contarRegistros("ventas"));

        assertEquals(46, consultarStock(1));

        assertEquals(38, consultarStock(2));

        assertEquals(28, consultarStock(3));
    }

    @Test
    void consultarCatalogoCorrectamente() throws Exception {

        CatalogoVentaRepository repositorio =
            new CatalogoVentaRepository();

        List<ArticuloVenta> articulos =
            repositorio.listarArticulos();

        assertEquals(4, articulos.size());

        assertTrue(articulos.stream().anyMatch(
            articulo -> articulo.getNombre().equals("Pollo frito")
        ));

        assertTrue(articulos.stream().anyMatch(
            articulo -> articulo.getNombre().equals("Helado")
        ));

        assertTrue(articulos.stream().anyMatch(
            articulo -> articulo.getNombre().equals("Papas")
        ));

        assertTrue(articulos.stream().anyMatch(
            articulo -> articulo.getNombre().equals("Combo familiar")
        ));
    }

    @Test
    void comprobarCategoriasDelCatalogo() throws Exception {

        CatalogoVentaRepository repositorio =
            new CatalogoVentaRepository();

        List<ArticuloVenta> articulos =
            repositorio.listarArticulos();

        assertTrue(articulos.stream().anyMatch(
            articulo -> articulo.getCategoria().equals("Helados")
        ));

        assertTrue(articulos.stream().anyMatch(
            articulo -> articulo.getCategoria().equals("Botanas")
        ));

        assertTrue(articulos.stream().anyMatch(
            articulo -> articulo.getCategoria().equals("Pollo frito")
        ));

        assertTrue(articulos.stream().anyMatch(
            articulo -> articulo.getCategoria().equals("Combos")
        ));
    }

}
