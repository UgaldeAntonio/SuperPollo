package com.superpollo;

import com.superpollo.modelo.ArticuloVenta;
import com.superpollo.repositorio.CatalogoVentaRepository;
import java.sql.SQLException;
import java.util.List;

public class PruebaCatalogoMariaDB {

    public static void main(String[] args) throws SQLException {

        CatalogoVentaRepository repositorio =
                new CatalogoVentaRepository();

        List<ArticuloVenta> articulos =
                repositorio.listarArticulos();

        System.out.println("Articulos disponibles:");

        for (ArticuloVenta articulo : articulos) {
            System.out.println(articulo);
        }

        System.out.println("Total de articulos: "
                + articulos.size());
    }
}