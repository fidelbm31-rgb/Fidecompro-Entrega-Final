
package com.fidecompro;

import java.io.Serializable;

public class RespuestaFidecompro implements Serializable {

    private static final long serialVersionUID = 1L;

    private boolean exitoso;
    private String mensaje;
    private Object datos;

    public RespuestaFidecompro(
            boolean exitoso, String mensaje, Object datos) {

        this.exitoso = exitoso;
        this.mensaje = mensaje;
        this.datos = datos;
    }

    public boolean isExitoso() {
        return exitoso;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Object getDatos() {
        return datos;
    }
}
