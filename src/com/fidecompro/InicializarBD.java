
package com.fidecompro;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class InicializarBD {

    public static void main(String[] args) {

        try (Connection conexion = ConexionBD.conectar()) {

            crearTabla(conexion, "CLIENTES",
                "CREATE TABLE CLIENTES ("
                + "IDENTIFICACION VARCHAR(30) NOT NULL PRIMARY KEY, "
                + "NOMBRE VARCHAR(120) NOT NULL, "
                + "TELEFONO VARCHAR(30), "
                + "CORREO VARCHAR(150))");

            crearTabla(conexion, "PRODUCTOS",
                "CREATE TABLE PRODUCTOS ("
                + "ID_PRODUCTO INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY "
                + "(START WITH 1, INCREMENT BY 1) PRIMARY KEY, "
                + "NOMBRE VARCHAR(120) NOT NULL, "
                + "DESCRIPCION VARCHAR(500), "
                + "TIPO VARCHAR(30), "
                + "PRECIO DECIMAL(12,2) NOT NULL, "
                + "EXISTENCIAS INTEGER NOT NULL)");

            crearTabla(conexion, "FACTURAS",
                "CREATE TABLE FACTURAS ("
                + "NUMERO INTEGER NOT NULL PRIMARY KEY, "
                + "FECHA DATE NOT NULL, "
                + "IDENTIFICACION_CLIENTE VARCHAR(30) NOT NULL, "
                + "TOTAL DECIMAL(12,2) NOT NULL, "
                + "CONSTRAINT FK_FACTURA_CLIENTE "
                + "FOREIGN KEY (IDENTIFICACION_CLIENTE) "
                + "REFERENCES CLIENTES(IDENTIFICACION))");

            crearTabla(conexion, "DETALLES_FACTURA",
                "CREATE TABLE DETALLES_FACTURA ("
                + "ID_DETALLE INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY "
                + "(START WITH 1, INCREMENT BY 1) PRIMARY KEY, "
                + "NUMERO_FACTURA INTEGER NOT NULL, "
                + "PRODUCTO_NOMBRE VARCHAR(120) NOT NULL, "
                + "TIPO_PRODUCTO VARCHAR(30), "
                + "CANTIDAD INTEGER NOT NULL, "
                + "PRECIO_UNITARIO DECIMAL(12,2) NOT NULL, "
                + "IMPORTE DECIMAL(12,2) NOT NULL, "
                + "CONSTRAINT FK_DETALLE_FACTURA "
                + "FOREIGN KEY (NUMERO_FACTURA) "
                + "REFERENCES FACTURAS(NUMERO))");

            System.out.println("Base de datos Fidecompro preparada.");
            
        } catch (SQLException ex) {

            System.out.println("Error al inicializar la base de datos:");
            ex.printStackTrace();
        }
    }

    private static void crearTabla(
            Connection conexion, String nombre, String sql)
            throws SQLException {

        DatabaseMetaData meta = conexion.getMetaData();

        try (ResultSet resultado = meta.getTables(
                null, "FIDECOMPRO", nombre, new String[]{"TABLE"})) {

            if (resultado.next()) {
                System.out.println("La tabla " + nombre + " ya existe.");
                return;
            }
        }

        try (Statement sentencia = conexion.createStatement()) {
            sentencia.executeUpdate(sql);
            System.out.println("Tabla " + nombre + " creada correctamente.");
        }
    }
}
