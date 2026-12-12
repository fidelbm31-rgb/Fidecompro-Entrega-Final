
package com.fidecompro;

import java.io.Serializable;

public abstract class Articulo implements Serializable {

    private String nombre;
    private String descripcion;
    private double precio;
    private int existencias;

    public Articulo(String nombre, String descripcion,
                    double precio, int existencias) {

        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.existencias = existencias;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getPrecio() {
        return precio;
    }

    public int getExistencias() {
        return existencias;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public void setExistencias(int existencias) {
        this.existencias = existencias;
    }

    public void descontar(int cantidad)
            throws ValidacionException {

        if (cantidad <= 0) {
            throw new ValidacionException(
                    "La cantidad debe ser mayor que cero.");
        }

        if (cantidad > existencias) {
            throw new ValidacionException(
                    "No hay existencias suficientes de " + nombre);
        }

        existencias -= cantidad;
    }

    @Override
    public String toString() {
        return nombre + " - " + getTipo()
                + " (₡" + String.format("%.2f", precio) + ")";
    }

    public abstract String getTipo();
}
