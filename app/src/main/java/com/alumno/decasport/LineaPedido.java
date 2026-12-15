/**
 * Representa una línea del pedido actual: un producto y cuántas unidades se han elegido.
 * No es una tabla de Room, solo vive en memoria mientras el usuario arma su pedido.
 * Autor: Hugo Rayo (Reto 2)
 */
package com.alumno.decasport;

import java.io.Serializable;

public class LineaPedido implements Serializable {
    private final Producto producto;
    private final int cantidad;

    public LineaPedido(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }

    // Lo que aporta esta línea al total del pedido
    public double getSubtotal() {
        return producto.getPrecio() * cantidad;
    }
}