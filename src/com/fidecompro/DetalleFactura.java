
package com.fidecompro;

import java.io.Serializable;

public class DetalleFactura implements Serializable {

    private Articulo producto;
    private int cantidad;

    public DetalleFactura(Articulo producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Articulo getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getImporte() {
        return producto.getPrecio() * cantidad;
    }
}
