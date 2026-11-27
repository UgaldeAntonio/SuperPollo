package com.superpollo.repositorio;

import com.superpollo.configuracion.ConexionSQLite;
import com.superpollo.modelo.ArticuloVenta;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CatalogoVentaRepository {

    public List<ArticuloVenta> listarArticulos()
            throws SQLException {

        List<ArticuloVenta> articulos = new ArrayList<>();

        String sql = """
            SELECT p.id_producto AS id, p.nombre,
                p.precio_unitario AS precio, 0 AS combo,
                c.nombre AS categoria
            FROM productos p
            INNER JOIN categorias c
                ON p.id_categoria = c.id_categoria
            WHERE p.activo = 1 AND p.stock_actual > 0

            UNION ALL

            SELECT id_combo AS id, nombre,
                precio_combo AS precio, 1 AS combo,
                'Combos' AS categoria
            FROM combos
            WHERE activo = 1
            AND (fecha_inicio IS NULL
                OR fecha_inicio <= date('now', 'localtime'))
            AND (fecha_fin IS NULL
                OR fecha_fin >= date('now', 'localtime'))

            ORDER BY combo, nombre
            """;

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet resultado = ps.executeQuery()) {

            while (resultado.next()) {

                ArticuloVenta articulo = new ArticuloVenta(
                    resultado.getInt("id"),
                    resultado.getString("nombre"),
                    BigDecimal.valueOf(
                        resultado.getLong("precio"), 2
                    ),
                    resultado.getBoolean("combo"),
                    resultado.getString("categoria")
                );

                articulos.add(articulo);
            }
        }

        return articulos;
    }
}