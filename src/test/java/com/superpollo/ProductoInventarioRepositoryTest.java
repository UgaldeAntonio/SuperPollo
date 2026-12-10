
package com.superpollo;

import com.superpollo.configuracion.ConexionBD;
import com.superpollo.modelo.Categoria;
import com.superpollo.modelo.Producto;
import com.superpollo.modelo.Inventario;
import com.superpollo.repositorio.CategoriaRepository;
import com.superpollo.repositorio.ProductoRepository;
import com.superpollo.repositorio.InventarioRepository;

import java.math.BigDecimal;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductoInventarioRepositoryTest {

    private static String urlAnterior;
    private static String usuarioAnterior;
    private static String passwordAnterior;

    @BeforeAll
    static void configurarConexion() {

        urlAnterior = System.getProperty("superpollo.db.url");
        usuarioAnterior = System.getProperty("superpollo.db.user");
        passwordAnterior = System.getProperty("superpollo.db.password");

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

    @AfterAll
    static void restaurarConexion() {

        restaurar("superpollo.db.url", urlAnterior);
        restaurar("superpollo.db.user", usuarioAnterior);
        restaurar("superpollo.db.password", passwordAnterior);
    }

    @Test
    void debeConsultarCategoriasProductosEInventario()
            throws Exception {

        CategoriaRepository categorias =
                new CategoriaRepository();

        ProductoRepository productos =
                new ProductoRepository();

        InventarioRepository inventario =
                new InventarioRepository();

        // Comprobar categorías
        assertFalse(
                categorias.listarTodas().isEmpty(),
                "Debe existir al menos una categoría."
        );

        Categoria categoria =
                categorias.buscarPorId(1).orElseThrow(
                        () -> new AssertionError(
                                "No se encontró la categoría."
                        )
                );

        assertTrue(categoria.getIdCategoria() > 0);

        // Comprobar productos
        assertFalse(
                productos.listarTodos().isEmpty(),
                "Debe existir al menos un producto."
        );

        Producto producto =
                productos.buscarPorId(1).orElseThrow(
                        () -> new AssertionError(
                                "No se encontró el producto."
                        )
                );

        assertTrue(producto.getPrecioUnitario()
                .compareTo(BigDecimal.ZERO) > 0);

        assertFalse(productos.listarActivos().isEmpty());

        // Comprobar inventario
        assertFalse(
                inventario.listarTodos().isEmpty(),
                "Debe existir inventario registrado."
        );

        Inventario existencia =
                inventario.buscarPorProducto(1).orElseThrow(
                        () -> new AssertionError(
                                "No se encontró el inventario."
                        )
                );

        assertTrue(existencia.getStockActual() >= 0);
        assertTrue(existencia.getStockMinimo() >= 0);
    }

    private static void restaurar(String nombre, String valor) {

        if (valor == null) {
            System.clearProperty(nombre);
        } else {
            System.setProperty(nombre, valor);
        }
    }
}
