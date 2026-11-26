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
            SELECT id_producto AS id, nombre,
                   precio_unitario AS precio, 0 AS combo
            FROM productos
            WHERE activo = 1 AND stock_actual > 0

            UNION ALL

            SELECT id_combo AS id, nombre,
                   precio_combo AS precio, 1 AS combo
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
                    resultado.getBoolean("combo")
                );

                articulos.add(articulo);
            }
        }

        return articulos;
    }
}