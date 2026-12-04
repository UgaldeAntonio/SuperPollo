package com.superpollo;

import com.superpollo.configuracion.ConexionMariaDB;
import com.superpollo.modelo.Venta;
import com.superpollo.modelo.ResumenVenta;
import com.superpollo.modelo.ArticuloVenta;
import com.superpollo.repositorio.ReservaRepository;
import com.superpollo.repositorio.ReporteVentaRepository;
import com.superpollo.repositorio.CatalogoVentaRepository;
import com.superpollo.servicio.VentaService;
import com.superpollo.servicio.TicketService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@Execution(ExecutionMode.SAME_THREAD)
public class VentaIntegracionTest {

    private static final String URL_PRUEBAS =
            "jdbc:mariadb://127.0.0.1:3307/superpollo_test";

    private String urlAnterior;
    private boolean conexionModificada;

    private final ReservaRepository reservas =
            new ReservaRepository();

    private final VentaService ventas =
            new VentaService();

    private final ReporteVentaRepository reportes =
            new ReporteVentaRepository();

    // Preparar una base limpia antes de cada prueba
    @BeforeEach
    void prepararBaseDatos() throws Exception {

        assumeTrue(Boolean.getBoolean("superpollo.integration"),
                "Las pruebas de MariaDB no estan habilitadas");

        urlAnterior = System.getProperty("superpollo.db.url");

        System.setProperty("superpollo.db.url", URL_PRUEBAS);

        conexionModificada = true;

        try (Connection con = ConexionMariaDB.conectar()) {

            // Evitar modificaciones en la base de desarrollo
            try (Statement st = con.createStatement();
                    ResultSet rs = st.executeQuery(
                            "SELECT DATABASE()")) {

                assertTrue(rs.next());

                assertEquals(
                        "superpollo_test", rs.getString(1));
            }

            con.setAutoCommit(false);

            try {

                limpiarBase(con);
                cargarDatos(con);

                con.commit();

            } catch (Exception e) {

                con.rollback();
                throw e;
            }
        }
    }

    @AfterEach
    void restaurarConexion() {

        if (!conexionModificada) {
            return;
        }

        if (urlAnterior == null) {

            System.clearProperty("superpollo.db.url");

        } else {

            System.setProperty(
                    "superpollo.db.url", urlAnterior);
        }
    }

    private void limpiarBase(Connection con)
            throws SQLException {

        String[] tablas = {
            "movimientos_inventario",
            "detalle_ventas",
            "ventas",
            "reserva_productos",
            "detalle_reservas",
            "reservas",
            "combo_detalle",
            "combos",
            "inventario",
            "productos",
            "categorias",
            "cajas",
            "usuarios",
            "roles"
        };

        try (Statement st = con.createStatement()) {

            for (String tabla : tablas) {

                st.executeUpdate("DELETE FROM " + tabla);
            }
        }
    }

    private void cargarDatos(Connection con)
            throws Exception {

        String contenido;

        try (InputStream archivo = getClass()
                .getResourceAsStream(
                        "/datos_prueba_mariadb.sql")) {

            if (archivo == null) {

                throw new IllegalStateException(
                        "No se encontro el archivo de datos");
            }

            contenido = new String(
                    archivo.readAllBytes(),
                    StandardCharsets.UTF_8);
        }

        contenido = contenido.replace("\uFEFF", "");

        contenido = contenido.replaceAll(
                "(?m)^\\s*--[^\\r\\n]*", "");

        try (Statement st = con.createStatement()) {

            for (String instruccion : contenido.split(";")) {

                String sql = instruccion.trim();

                if (sql.isEmpty()
                        || sql.equalsIgnoreCase("START TRANSACTION")
                        || sql.equalsIgnoreCase("COMMIT")) {

                    continue;
                }

                if (!sql.toUpperCase(java.util.Locale.ROOT)
                        .startsWith("INSERT INTO ")) {

                    throw new IllegalStateException(
                            "Instruccion no permitida en datos de prueba");
                }

                st.executeUpdate(sql);
            }
        }
    }

    private int consultarEntero(String sql, int... parametros)
            throws SQLException {

        try (Connection con = ConexionMariaDB.conectar();
                PreparedStatement ps =
                        con.prepareStatement(sql)) {

            for (int i = 0; i < parametros.length; i++) {

                ps.setInt(i + 1, parametros[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {

                assertTrue(rs.next());

                return rs.getInt(1);
            }
        }
    }

    private int consultarStock(int idProducto)
            throws SQLException {

        return consultarEntero("""
                SELECT stock_actual
                FROM inventario
                WHERE id_producto = ?
                """, idProducto);
    }

    private int contarVentas() throws SQLException {

        return consultarEntero(
                "SELECT COUNT(*) FROM ventas");
    }

    private int contarDetalles() throws SQLException {

        return consultarEntero(
                "SELECT COUNT(*) FROM detalle_ventas");
    }

    private int contarSalidas() throws SQLException {

        return consultarEntero("""
                SELECT COUNT(*)
                FROM movimientos_inventario
                WHERE tipo_movimiento = 'SALIDA'
                """);
    }

    private String consultarEstado(int idReserva)
            throws SQLException {

        String sql = """
                SELECT estado FROM reservas
                WHERE id_reserva = ?
                """;

        try (Connection con = ConexionMariaDB.conectar();
                PreparedStatement ps =
                        con.prepareStatement(sql)) {

            ps.setInt(1, idReserva);

            try (ResultSet rs = ps.executeQuery()) {

                assertTrue(rs.next());

                return rs.getString("estado");
            }
        }
    }

    private int prepararVenta() throws SQLException {

        int idReserva = reservas.crearReserva(1, 1);

        reservas.reservarProducto(
                idReserva, 1, 1, 1, 2);

        reservas.reservarCombo(
                idReserva, 1, 1, 2, 1);

        return idReserva;
    }

    private Venta registrarVenta() throws SQLException {

        return ventas.confirmarVenta(
                prepararVenta(), 1, 1,
                new BigDecimal("500.00"));
    }

    // Prueba 1
    @Test
    void comprobarBaseDePruebas() throws Exception {

        int tablas = consultarEntero("""
                SELECT COUNT(*)
                FROM information_schema.TABLES
                WHERE TABLE_SCHEMA = DATABASE()
                    AND ENGINE = 'InnoDB'
                """);

        assertEquals(14, tablas);
    }

    // Prueba 2
    @Test
    void comprobarExistenciasIniciales() throws Exception {

        assertEquals(50, consultarStock(1));
        assertEquals(40, consultarStock(2));
        assertEquals(30, consultarStock(3));
        assertEquals(3, consultarStock(4));
    }

    // Prueba 3
    @Test
    void registrarVentaCorrectamente() throws Exception {

        Venta venta = registrarVenta();

        assertTrue(venta.getIdVenta() > 0);

        assertEquals(new BigDecimal("420.00"),
                venta.getTotal());

        assertEquals(new BigDecimal("80.00"),
                venta.getCambio());

        assertEquals("COMPLETADA", venta.getEstado());

        assertEquals("COMPLETADA",
                consultarEstado(venta.getIdReserva()));

        assertTrue(reservas.consultarCarrito(
                venta.getIdReserva(), 1, 1).isEmpty());
    }

    // Prueba 4
    @Test
    void comprobarRegistrosDeVenta() throws Exception {

        registrarVenta();

        assertEquals(1, contarVentas());
        assertEquals(2, contarDetalles());
        assertEquals(3, contarSalidas());
    }

    // Prueba 5
    @Test
    void descontarExistenciasCorrectamente()
            throws Exception {

        registrarVenta();

        assertEquals(46, consultarStock(1));
        assertEquals(38, consultarStock(2));
        assertEquals(28, consultarStock(3));
        assertEquals(3, consultarStock(4));
    }

    // Prueba 6
    @Test
    void rechazarPagoInsuficiente() throws Exception {

        int idReserva = prepararVenta();

        SQLException error = assertThrows(
                SQLException.class,
                () -> ventas.confirmarVenta(
                        idReserva, 1, 1,
                        new BigDecimal("100.00")));

        assertEquals("Efectivo insuficiente",
                error.getMessage());

        assertEquals(0, contarVentas());
        assertEquals(0, contarDetalles());
        assertEquals(0, contarSalidas());

        assertEquals(50, consultarStock(1));

        assertEquals("ACTIVA",
                consultarEstado(idReserva));

        assertEquals(2, reservas.consultarCarrito(
                idReserva, 1, 1).size());
    }

    // Prueba 7
    @Test
    void rechazarCarritoVacio() throws Exception {

        int idReserva = reservas.crearReserva(1, 1);

        assertThrows(SQLException.class,
                () -> ventas.confirmarVenta(
                        idReserva, 1, 1,
                        new BigDecimal("500.00")));

        assertEquals(0, contarVentas());
        assertEquals(0, contarDetalles());
        assertEquals(0, contarSalidas());
    }

    // Prueba 8
    @Test
    void comprobarRollbackParcial() throws Exception {

        int idReserva = reservas.crearReserva(1, 1);

        reservas.reservarProducto(
                idReserva, 1, 1, 1, 1);

        reservas.reservarProducto(
                idReserva, 1, 1, 2, 3);

        SQLException error = assertThrows(
                SQLException.class,
                () -> ventas.confirmarVenta(
                        idReserva, 1, 1,
                        new BigDecimal("200.00")));

        assertTrue(error.getMessage().contains(
                "Fallo controlado de prueba"));

        assertEquals(0, contarVentas());
        assertEquals(0, contarDetalles());
        assertEquals(0, contarSalidas());

        assertEquals(50, consultarStock(1));
        assertEquals(40, consultarStock(2));
        assertEquals(30, consultarStock(3));
        assertEquals(3, consultarStock(4));

        assertEquals("ACTIVA",
                consultarEstado(idReserva));

        assertEquals(2, reservas.consultarCarrito(
                idReserva, 1, 1).size());
    }

    // Prueba 9
    @Test
    void consultarReporteDeVentas() throws Exception {

        registrarVenta();

        List<ResumenVenta> resultado =
                reportes.listarVentas();

        assertEquals(1, resultado.size());

        assertEquals(new BigDecimal("420.00"),
                resultado.get(0).getTotal());

        assertEquals(1, resultado.get(0).getIdCaja());

        assertEquals(1, resultado.get(0).getIdUsuario());

        assertEquals("COMPLETADA",
                resultado.get(0).getEstado());
    }

    // Prueba 10
    @Test
    void filtrarVentasPorFecha() throws Exception {

        Venta venta = registrarVenta();

        LocalDate fecha =
                venta.getFecha().toLocalDate();

        assertEquals(1, reportes.listarVentasPorFecha(
                fecha, fecha).size());

        LocalDate ayer = fecha.minusDays(1);

        assertTrue(reportes.listarVentasPorFecha(
                ayer, ayer).isEmpty());
    }

    // Prueba 11
    @Test
    void recuperarVentaAnterior() throws Exception {

        Venta original = registrarVenta();

        Venta recuperada = reportes.buscarVentaPorId(
                original.getIdVenta());

        assertNotNull(recuperada);

        assertEquals(original.getFolioTicket(),
                recuperada.getFolioTicket());

        assertEquals(original.getIdCaja(),
                recuperada.getIdCaja());

        assertEquals(original.getIdReserva(),
                recuperada.getIdReserva());

        assertEquals(original.getTotal(),
                recuperada.getTotal());

        assertEquals(original.getCambio(),
                recuperada.getCambio());

        assertTrue(Duration.between(
                original.getFecha(),
                recuperada.getFecha()).abs()
                .compareTo(Duration.ofSeconds(1)) <= 0);
    }

    // Prueba 12
    @Test
    void generarTicketCorrectamente() throws Exception {

        Venta venta = registrarVenta();

        TicketService tickets = new TicketService();

        String ticket = tickets.generarTicket(venta);

        assertTrue(ticket.contains(
                venta.getFolioTicket()));

        assertTrue(ticket.contains("Caja 1"));
        assertTrue(ticket.contains("Pollo frito"));
        assertTrue(ticket.contains("Combo familiar"));
        assertTrue(ticket.contains("Total: $420.00"));

        assertTrue(ticket.contains(
                "Efectivo recibido: $500.00"));

        assertTrue(ticket.contains("Cambio: $80.00"));
    }

    // Prueba 13
    @Test
    void consultarCatalogoCorrectamente()
            throws Exception {

        CatalogoVentaRepository catalogo =
                new CatalogoVentaRepository();

        List<ArticuloVenta> articulos =
                catalogo.listarArticulos();

        assertEquals(6, articulos.size());

        for (String nombre : List.of(
                "Pollo frito",
                "Helado",
                "Papas",
                "Refresco",
                "Combo individual",
                "Combo familiar")) {

            assertTrue(articulos.stream().anyMatch(
                    a -> a.getNombre().equals(nombre)));
        }
    }

    // Prueba 14
    @Test
    void comprobarCategoriasDelCatalogo()
            throws Exception {

        CatalogoVentaRepository catalogo =
                new CatalogoVentaRepository();

        List<ArticuloVenta> articulos =
                catalogo.listarArticulos();

        for (String categoria : List.of(
                "Pollo",
                "Helados",
                "Botanas",
                "Bebidas",
                "Combos")) {

            assertTrue(articulos.stream().anyMatch(
                    a -> a.getCategoria().equals(categoria)));
        }
    }

    // Prueba 15
    @Test
    void rechazarCobroDuplicado() throws Exception {

        Venta venta = registrarVenta();

        assertThrows(SQLException.class,
                () -> ventas.confirmarVenta(
                        venta.getIdReserva(), 1, 1,
                        new BigDecimal("500.00")));

        assertEquals(1, contarVentas());
        assertEquals(2, contarDetalles());
        assertEquals(3, contarSalidas());

        assertEquals(46, consultarStock(1));
    }

    // Prueba 16
    @Test
    void rechazarCobroDeReservaAjena() throws Exception {

        int idReserva = prepararVenta();

        assertThrows(SQLException.class,
                () -> ventas.confirmarVenta(
                        idReserva, 2, 2,
                        new BigDecimal("500.00")));

        assertThrows(SQLException.class,
                () -> ventas.confirmarVenta(
                        idReserva, 1, 2,
                        new BigDecimal("500.00")));

        assertThrows(SQLException.class,
                () -> ventas.confirmarVenta(
                        idReserva, 2, 1,
                        new BigDecimal("500.00")));

        assertEquals(0, contarVentas());

        assertEquals("ACTIVA",
                consultarEstado(idReserva));

        assertEquals(2, reservas.consultarCarrito(
                idReserva, 1, 1).size());
    }

    // Prueba 17
    @Test
    void comprobarReservasSimultaneas()
            throws Exception {

        int[] ids = {
            reservas.crearReserva(1, 1),
            reservas.crearReserva(2, 2),
            reservas.crearReserva(3, 3)
        };

        ExecutorService ejecutor =
                Executors.newFixedThreadPool(3);

        CyclicBarrier inicio = new CyclicBarrier(3);

        try {

            Future<Boolean> caja1 = ejecutor.submit(
                    () -> intentarReserva(ids[0], 1, inicio));

            Future<Boolean> caja2 = ejecutor.submit(
                    () -> intentarReserva(ids[1], 2, inicio));

            Future<Boolean> caja3 = ejecutor.submit(
                    () -> intentarReserva(ids[2], 3, inicio));

            int aceptadas = 0;

            for (Future<Boolean> resultado :
                    List.of(caja1, caja2, caja3)) {

                if (resultado.get(60, TimeUnit.SECONDS)) {
                    aceptadas++;
                }
            }

            assertEquals(1, aceptadas);

            int reservados = 0;

            for (int i = 0; i < ids.length; i++) {

                reservados += reservas.consultarCarrito(
                        ids[i], i + 1, i + 1)
                        .stream()
                        .mapToInt(d -> d.getCantidad())
                        .sum();
            }

            assertEquals(2, reservados);
            assertEquals(3, consultarStock(4));

        } finally {

            ejecutor.shutdownNow();

            assertTrue(ejecutor.awaitTermination(
                    60, TimeUnit.SECONDS));
        }
    }

    private boolean intentarReserva(
            int idReserva, int idCaja,
            CyclicBarrier inicio) throws Exception {

        inicio.await(10, TimeUnit.SECONDS);

        try {

            reservas.reservarProducto(
                    idReserva, idCaja, idCaja, 4, 2);

            return true;

        } catch (SQLException e) {

            if (!e.getMessage().startsWith(
                    "Existencias insuficientes")) {

                throw e;
            }

            return false;
        }
    }

    // Prueba 18
    @Test
    void comprobarCobrosSimultaneos()
            throws Exception {

        int reserva1 = reservas.crearReserva(1, 1);
        int reserva2 = reservas.crearReserva(2, 2);

        reservas.reservarProducto(
                reserva1, 1, 1, 3, 1);

        reservas.reservarProducto(
                reserva2, 2, 2, 3, 1);

        ExecutorService ejecutor =
                Executors.newFixedThreadPool(3);

        CyclicBarrier inicio = new CyclicBarrier(3);

        try {

            Future<Boolean> cobro1 = ejecutor.submit(
                    () -> intentarCobro(reserva1, 1, inicio));

            Future<Boolean> cobro2 = ejecutor.submit(
                    () -> intentarCobro(reserva2, 2, inicio));

            Future<Boolean> duplicado = ejecutor.submit(
                    () -> intentarCobro(reserva1, 1, inicio));

            int aceptados = 0;

            for (Future<Boolean> resultado :
                    List.of(cobro1, cobro2, duplicado)) {

                if (resultado.get(60, TimeUnit.SECONDS)) {
                    aceptados++;
                }
            }

            assertEquals(2, aceptados);

            assertEquals(2, contarVentas());
            assertEquals(2, contarDetalles());
            assertEquals(2, contarSalidas());

            assertEquals(28, consultarStock(3));

            assertEquals("COMPLETADA",
                    consultarEstado(reserva1));

            assertEquals("COMPLETADA",
                    consultarEstado(reserva2));

        } finally {

            ejecutor.shutdownNow();

            assertTrue(ejecutor.awaitTermination(
                    60, TimeUnit.SECONDS));
        }
    }

    private boolean intentarCobro(
            int idReserva, int idCaja,
            CyclicBarrier inicio) throws Exception {

        inicio.await(10, TimeUnit.SECONDS);

        try {

            Venta venta = ventas.confirmarVenta(
                    idReserva, idCaja, idCaja,
                    new BigDecimal("50.00"));

            assertEquals(new BigDecimal("20.00"),
                    venta.getCambio());

            return true;

        } catch (SQLException e) {

            if (!"La reserva no pertenece al cajero o no esta vigente"
                    .equals(e.getMessage())) {

                throw e;
            }

            return false;
        }
    }
}