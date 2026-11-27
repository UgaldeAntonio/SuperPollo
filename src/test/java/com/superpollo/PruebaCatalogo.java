package com.superpollo;

import com.superpollo.modelo.ArticuloVenta;
import com.superpollo.repositorio.CatalogoVentaRepository;

public class PruebaCatalogo {

    public static void main(String[] args) throws Exception {

        CatalogoVentaRepository repositorio =
            new CatalogoVentaRepository();

        for (ArticuloVenta articulo : repositorio.listarArticulos()) {

            System.out.println(
                "ID: " + articulo.getId()
                + " | Nombre: " + articulo.getNombre()
                + " | Precio: $" + articulo.getPrecio()
                + " | Categoria: " + articulo.getCategoria()
            );
        }
    }
}
