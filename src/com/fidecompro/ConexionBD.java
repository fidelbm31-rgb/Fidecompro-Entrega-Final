
package com.fidecompro;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL =
            "jdbc:derby://localhost:1527/FidecomproDB";

    private static final String USUARIO = "fidecompro";

    private static final String CLAVE = "Fidecompro2026";

    public static Connection conectar() throws SQLException {

        try {
            Class.forName("org.apache.derby.client.ClientAutoloadedDriver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException(
                    "No se encontró el controlador Derby.", ex);
        }

        return DriverManager.getConnection(
                URL, USUARIO, CLAVE);
    }
}
