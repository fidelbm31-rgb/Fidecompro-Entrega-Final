
package com.fidecompro;

public class ProductoElectrico extends Articulo {

    public ProductoElectrico(String nombre, String descripcion,
                             double precio, int existencias) {

        super(nombre, descripcion, precio, existencias);
    }

    @Override
    public String getTipo() {
        return "Eléctrico";
    }
}
