
package com.fidecompro;

public class Usuario {

    private String nombre;
    private String clave;

    public Usuario(String nombre, String clave) {
        this.nombre = nombre;
        this.clave = clave;
    }

    public boolean validar(String usuario, String password) {

        return nombre.equals(usuario)
                && clave.equals(password);
    }

    public String getNombre() {
        return nombre;
    }
}
