
package com.fidecompro;

public class ProductoGeneral extends Articulo {

    public ProductoGeneral(String nombre, String descripcion,
                           double precio, int existencias) {

        super(nombre, descripcion, precio, existencias);
    }

    @Override
    public String getTipo() {
        return "General";
    }
}
