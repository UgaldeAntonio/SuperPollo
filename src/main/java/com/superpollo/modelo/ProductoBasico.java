package com.superpollo.modelo;

/**
 * Datos minimos de un producto activo, para elegirlo al armar un combo.
 */
public record ProductoBasico(int id, String nombre) {

    @Override
    public String toString() {
        return nombre;
    }
}
