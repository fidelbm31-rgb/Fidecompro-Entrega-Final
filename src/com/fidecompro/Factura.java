
package com.fidecompro;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Factura implements Serializable {

    private int numero;
    private LocalDate fecha;
    private Cliente cliente;
    private List<DetalleFactura> detalles;

    public Factura(int numero, Cliente cliente) {

        this.numero = numero;
        this.cliente = cliente;
        this.fecha = LocalDate.now();
        this.detalles = new ArrayList<>();
    }

    public void agregarDetalle(Articulo producto, int cantidad)
            throws ValidacionException {

        if (producto == null) {
            throw new ValidacionException(
                    "Seleccione un producto.");
        }

        if (cantidad <= 0) {
            throw new ValidacionException(
                    "La cantidad debe ser mayor que cero.");
        }

        if (cantidad > producto.getExistencias()) {
            throw new ValidacionException(
                    "Existencias insuficientes.");
        }

        producto.descontar(cantidad);

        detalles.add(
                new DetalleFactura(producto, cantidad));
    }

    public double getSubtotal() {

        double total = 0;

        for (DetalleFactura detalle : detalles) {
            total += detalle.getImporte();
        }

        return total;
    }

    public int getNumero() {
        return numero;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public List<DetalleFactura> getDetalles() {
        return detalles;
    }
}
