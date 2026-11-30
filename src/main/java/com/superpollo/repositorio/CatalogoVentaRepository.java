package com.superpollo.repositorio;

import com.superpollo.configuracion.ConexionMariaDB;
import com.superpollo.modelo.ArticuloVenta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CatalogoVentaRepository {

    public List<ArticuloVenta> listarArticulos()
            throws SQLException {

        List<ArticuloVenta> articulos = new ArrayList<>();

        String sql = """
            WITH reservados AS (
                SELECT rp.id_producto,
                    SUM(rp.cantidad) AS cantidad
                FROM reserva_productos rp
                INNER JOIN detalle_reservas dr
                    ON rp.id_detalle_reserva = dr.id_detalle_reserva
                INNER JOIN reservas r
                    ON dr.id_reserva = r.id_reserva
                WHERE r.estado = 'ACTIVA'
                    AND r.fecha_expiracion > NOW()
                GROUP BY rp.id_producto
            ),
            disponibles AS (
                SELECT i.id_producto,
                    i.stock_actual - COALESCE(r.cantidad, 0)
                        AS cantidad
                FROM inventario i
                LEFT JOIN reservados r
                    ON i.id_producto = r.id_producto
            )

            SELECT p.id_producto AS id, p.nombre,
                p.precio_unitario AS precio, 0 AS combo,
                c.nombre AS categoria
            FROM productos p
            INNER JOIN categorias c
                ON p.id_categoria = c.id_categoria
            INNER JOIN disponibles d
                ON p.id_producto = d.id_producto
            WHERE p.activo = 1
                AND c.activo = 1
                AND d.cantidad > 0

            UNION ALL

            SELECT co.id_combo AS id, co.nombre,
                co.precio_combo AS precio, 1 AS combo,
                'Combos' AS categoria
            FROM combos co
            WHERE co.activo = 1
                AND (co.fecha_inicio IS NULL
                    OR co.fecha_inicio <= CURRENT_DATE())
                AND (co.fecha_fin IS NULL
                    OR co.fecha_fin >= CURRENT_DATE())
                AND EXISTS (
                    SELECT 1
                    FROM combo_detalle cd
                    WHERE cd.id_combo = co.id_combo
                )
                AND NOT EXISTS (
                    SELECT 1
                    FROM combo_detalle cd
                    INNER JOIN productos p
                        ON cd.id_producto = p.id_producto
                    INNER JOIN categorias c
                        ON p.id_categoria = c.id_categoria
                    LEFT JOIN disponibles d
                        ON cd.id_producto = d.id_producto
                    WHERE cd.id_combo = co.id_combo
                        AND (
                            p.activo = 0
                            OR c.activo = 0
                            OR COALESCE(d.cantidad, 0) < cd.cantidad
                        )
                )

            ORDER BY combo, nombre
            """;

        try (Connection conexion = ConexionMariaDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet resultado = ps.executeQuery()) {

            while (resultado.next()) {

                ArticuloVenta articulo = new ArticuloVenta(
                    resultado.getInt("id"),
                    resultado.getString("nombre"),
                    resultado.getBigDecimal("precio"),
                    resultado.getBoolean("combo"),
                    resultado.getString("categoria")
                );

                articulos.add(articulo);
            }
        }

        return articulos;
    }
}