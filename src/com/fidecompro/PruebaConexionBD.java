package com.fidecompro;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexionBD {

    public static void main(String[] args) {

        try (Connection conexion = ConexionBD.conectar()) {

            System.out.println("CONEXIÓN EXITOSA");
            System.out.println("Fidecompro está conectado a Derby.");

        } catch (SQLException ex) {

            System.out.println("ERROR DE CONEXIÓN");
            ex.printStackTrace();
        }
    }
}