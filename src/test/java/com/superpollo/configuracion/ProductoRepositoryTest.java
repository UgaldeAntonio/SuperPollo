
package com.superpollo;

import com.superpollo.configuracion.ConexionBD;
import com.superpollo.modelo.Producto;
import com.superpollo.repositorio.ProductoRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductoRepositoryTest {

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
    void debeRegistrarBuscarActualizarYDesactivarProducto()
            throws Exception {

        ProductoRepository repositorio =
                new ProductoRepository();

        String identificador =
                String.valueOf(System.currentTimeMillis());

        String codigo = "PRUEBA-" + identificador;

        Producto producto = new Producto(
                0,
                1,
                codigo,
                "Producto prueba " + identificador,
                "Producto temporal de prueba",
                new BigDecimal("12.50"),
                true
        );

        // Registrar producto
        idProductoPrueba = repositorio.guardar(producto);

        assertTrue(idProductoPrueba > 0);

        // Buscar por identificador
        Producto encontrado =
                repositorio.buscarPorId(idProductoPrueba)
                        .orElseThrow();

        assertEquals(codigo, encontrado.getCodigoBarras());

        // Comprobar precio
        assertEquals(
                0,
                new BigDecimal("12.50").compareTo(
                        encontrado.getPrecioUnitario()
                )
        );

        // Buscar por código de barras
        assertTrue(
                repositorio.buscarPorCodigoBarras(codigo).isPresent()
        );

        // Buscar por nombre
        assertFalse(
                repositorio.buscarPorNombre(
                        "Producto prueba " + identificador
                ).isEmpty()
        );

        // Actualizar producto
        producto.setNombre("Producto actualizado " + identificador);
        producto.setPrecioUnitario(new BigDecimal("15.75"));

        assertTrue(repositorio.actualizar(producto));

        Producto actualizado =
                repositorio.buscarPorId(idProductoPrueba)
                        .orElseThrow();

        assertEquals(
                0,
                new BigDecimal("15.75").compareTo(
                        actualizado.getPrecioUnitario()
                )
        );

        // Desactivar producto
        assertTrue(
                repositorio.cambiarEstado(idProductoPrueba, false)
        );

        Producto desactivado =
                repositorio.buscarPorId(idProductoPrueba)
                        .orElseThrow();

        assertFalse(desactivado.isActivo());
    }

    @AfterAll
    static void limpiarPrueba() throws SQLException {

        try {
            if (idProductoPrueba != null) {


try (Connection conexion = ConexionBD.conectar()) {

    // Primero eliminar el inventario del producto temporal.
    try (PreparedStatement ps = conexion.prepareStatement(
            "DELETE FROM inventario WHERE id_producto = ?"
    )) {

        ps.setInt(1, idProductoPrueba);
        ps.executeUpdate();
    }

    // Después eliminar el producto temporal.
    try (PreparedStatement ps = conexion.prepareStatement(
            "DELETE FROM productos WHERE id_producto = ?"
    )) {

        ps.setInt(1, idProductoPrueba);
        ps.executeUpdate();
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
