
package com.superpollo;

import com.superpollo.configuracion.ConexionBD;
import com.superpollo.modelo.Producto;
import com.superpollo.modelo.Inventario;
import com.superpollo.modelo.MovimientoInventario;
import com.superpollo.repositorio.ProductoRepository;
import com.superpollo.repositorio.InventarioRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InventarioRepositoryTest {

    private static Integer idProductoPrueba;
    private static String urlAnterior;
    private static String usuarioAnterior;
    private static String passwordAnterior;

    @BeforeAll
    static void configurarConexion() {

        urlAnterior = System.getProperty("superpollo.db.url");
        usuarioAnterior = System.getProperty("superpollo.db.user");
        passwordAnterior =
                System.getProperty("superpollo.db.password");

        String password =
                System.getenv("SUPERPOLLO_TEST_DB_PASSWORD");

        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Falta configurar la contraseña de pruebas."
            );
        }

        System.setProperty(
                "superpollo.db.url",
                "jdbc:mariadb://127.0.0.1:3307/superpollo_test_3fn"
        );

        System.setProperty(
                "superpollo.db.user",
                "superpollo_test_app"
        );

        System.setProperty(
                "superpollo.db.password",
                password
        );
    }

    @Test
    void debeRegistrarEntradasSalidasYValidarExistencias()
            throws Exception {

        ProductoRepository productos =
                new ProductoRepository();

        InventarioRepository inventario =
                new InventarioRepository();

        int idCategoria = obtenerIdCategoriaActiva();
        int idUsuario = obtenerIdUsuarioActivo();

        String codigo =
                "INV-TEST-" + UUID.randomUUID();

        Producto producto = new Producto(
                0,
                idCategoria,
                codigo,
                "Producto temporal inventario",
                "Registro temporal para pruebas",
                new BigDecimal("1.00"),
                true
        );

        idProductoPrueba = productos.guardar(producto);

        // Verificar que el inventario se creó automáticamente.
        Inventario inventarioCreado = inventario
                .buscarPorProducto(idProductoPrueba)
                .orElseThrow();

                assertEquals(0, inventarioCreado.getStockActual());
                assertEquals(0, inventarioCreado.getStockMinimo());

        // Configurar las existencias iniciales de la prueba.
        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement("""
                UPDATE inventario
                SET stock_actual = ?,
                        stock_minimo = ?
                WHERE id_producto = ?
                """)) {

                ps.setInt(1, 10);
                ps.setInt(2, 2);
                ps.setInt(3, idProductoPrueba);

                assertEquals(1, ps.executeUpdate());
        }


        // Consultar inventario inicial.
        Inventario inicial = inventario
                .buscarPorProducto(idProductoPrueba)
                .orElseThrow();

        assertEquals(10, inicial.getStockActual());

        // Registrar entrada de 3 unidades.
        inventario.registrarEntrada(
                idProductoPrueba,
                3,
                idUsuario,
                "Prueba entrada inventario"
        );

        Inventario despuesEntrada = inventario
                .buscarPorProducto(idProductoPrueba)
                .orElseThrow();

        assertEquals(13, despuesEntrada.getStockActual());

        // Registrar salida de 2 unidades.
        inventario.registrarSalida(
                idProductoPrueba,
                2,
                idUsuario,
                "Prueba salida inventario"
        );

        Inventario despuesSalida = inventario
                .buscarPorProducto(idProductoPrueba)
                .orElseThrow();

        assertEquals(11, despuesSalida.getStockActual());

        // Comprobar historial.
        List<MovimientoInventario> movimientos =
                inventario.listarMovimientos(idProductoPrueba);

        assertEquals(2, movimientos.size());

        assertTrue(movimientos.stream().anyMatch(
                m -> "ENTRADA".equals(m.getTipoMovimiento())
                        && m.getCantidad() == 3
        ));

        assertTrue(movimientos.stream().anyMatch(
                m -> "SALIDA".equals(m.getTipoMovimiento())
                        && m.getCantidad() == 2
        ));

        // Comprobar que no permite retirar existencias insuficientes.
        assertThrows(
                IllegalArgumentException.class,
                () -> inventario.registrarSalida(
                        idProductoPrueba,
                        50,
                        idUsuario,
                        "Prueba de existencias insuficientes"
                )
        );

        // Verificar que el stock no cambió.
        Inventario despuesError = inventario
                .buscarPorProducto(idProductoPrueba)
                .orElseThrow();

        assertEquals(11, despuesError.getStockActual());

        // El movimiento rechazado no debe registrarse.
        assertEquals(
                2,
                inventario.listarMovimientos(
                        idProductoPrueba
                ).size()
        );
    }

    private static int obtenerIdCategoriaActiva()
            throws SQLException {

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement("""
                     SELECT id_categoria
                     FROM categorias
                     WHERE activo = 1
                     ORDER BY id_categoria
                     LIMIT 1
                     """);
             ResultSet rs = ps.executeQuery()) {

            if (!rs.next()) {
                throw new SQLException(
                        "No existe una categoría activa."
                );
            }

            return rs.getInt(1);
        }
    }

    private static int obtenerIdUsuarioActivo()
            throws SQLException {

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement("""
                     SELECT id_usuario
                     FROM usuarios
                     WHERE activo = 1
                     ORDER BY id_usuario
                     LIMIT 1
                     """);
             ResultSet rs = ps.executeQuery()) {

            if (!rs.next()) {
                throw new SQLException(
                        "No existe un usuario activo."
                );
            }

            return rs.getInt(1);
        }
    }

    @AfterAll
    static void limpiarPrueba() throws SQLException {

        try {
            if (idProductoPrueba != null) {

                try (Connection conexion = ConexionBD.conectar()) {

                    conexion.setAutoCommit(false);

                    try {
                        // Eliminar primero los movimientos.
                        try (PreparedStatement ps =
                                     conexion.prepareStatement("""
                                             DELETE FROM movimientos_inventario
                                             WHERE id_producto = ?
                                             """)) {

                            ps.setInt(1, idProductoPrueba);
                            ps.executeUpdate();
                        }

                        // Eliminar su inventario.
                        try (PreparedStatement ps =
                                     conexion.prepareStatement("""
                                             DELETE FROM inventario
                                             WHERE id_producto = ?
                                             """)) {

                            ps.setInt(1, idProductoPrueba);
                            ps.executeUpdate();
                        }

                        // Finalmente eliminar el producto.
                        try (PreparedStatement ps =
                                     conexion.prepareStatement("""
                                             DELETE FROM productos
                                             WHERE id_producto = ?
                                             """)) {

                            ps.setInt(1, idProductoPrueba);
                            ps.executeUpdate();
                        }

                        conexion.commit();

                    } catch (SQLException e) {
                        conexion.rollback();
                        throw e;
                    }
                }
            }
        } finally {
            restaurar("superpollo.db.url", urlAnterior);
            restaurar("superpollo.db.user", usuarioAnterior);
            restaurar("superpollo.db.password", passwordAnterior);
        }
    }

    private static void restaurar(String nombre, String valor) {

        if (valor == null) {
            System.clearProperty(nombre);
        } else {
            System.setProperty(nombre, valor);
        }
    }
}
