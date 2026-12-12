
package com.fidecompro;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class SolicitudFidecompro implements Serializable {

    private static final long serialVersionUID = 1L;

    private String operacion;

    private String identificacion;
    private String nombre;
    private String telefono;
    private String correo;

    private String descripcion;
    private String tipo;

    private double precio;
    private double total;

    private int existencias;
    private int numeroFactura;

    private List<DetalleSolicitud> detalles;

    public SolicitudFidecompro(String operacion) {
        this.operacion = operacion;
        this.detalles = new ArrayList<>();
    }

    public String getOperacion() {
        return operacion;
    }

    public void setOperacion(String operacion) {
        this.operacion = operacion;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public void setIdentificacion(String identificacion) {
        this.identificacion = identificacion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public int getExistencias() {
        return existencias;
    }

    public void setExistencias(int existencias) {
        this.existencias = existencias;
    }

    public int getNumeroFactura() {
        return numeroFactura;
    }

    public void setNumeroFactura(int numeroFactura) {
        this.numeroFactura = numeroFactura;
    }

    public List<DetalleSolicitud> getDetalles() {
        return detalles;
    }

    public void agregarDetalle(DetalleSolicitud detalle) {
        detalles.add(detalle);
    }

    public static class DetalleSolicitud implements Serializable {

        private static final long serialVersionUID = 1L;

        private String nombreProducto;
        private String tipoProducto;
        private int cantidad;
        private double precioUnitario;
        private double importe;

        public DetalleSolicitud(
                String nombreProducto,
                String tipoProducto,
                int cantidad,
                double precioUnitario,
                double importe) {

            this.nombreProducto = nombreProducto;
            this.tipoProducto = tipoProducto;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
            this.importe = importe;
        }

        public String getNombreProducto() {
            return nombreProducto;
        }

        public String getTipoProducto() {
            return tipoProducto;
        }

        public int getCantidad() {
            return cantidad;
        }

        public double getPrecioUnitario() {
            return precioUnitario;
        }

        public double getImporte() {
            return importe;
        }
    }
}
