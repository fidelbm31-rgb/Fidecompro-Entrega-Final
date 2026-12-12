
package com.fidecompro;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Almacenamiento {

    public static void guardar(
            List<Cliente> clientes,
            List<Articulo> productos) throws IOException {

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {
                guardarClientes(conexion, clientes);
                guardarProductos(conexion, productos);

                conexion.commit();

            } catch (SQLException ex) {
                conexion.rollback();
                throw ex;
            }

        } catch (SQLException ex) {
            throw new IOException(
                    "Error al guardar los datos en Derby.", ex);
        }
    }

    private static void guardarClientes(
            Connection conexion,
            List<Cliente> clientes) throws SQLException {

        String actualizar =
                "UPDATE CLIENTES SET NOMBRE=?, TELEFONO=?, CORREO=? "
                + "WHERE IDENTIFICACION=?";

        String insertar =
                "INSERT INTO CLIENTES "
                + "(IDENTIFICACION, NOMBRE, TELEFONO, CORREO) "
                + "VALUES (?, ?, ?, ?)";

        for (Cliente c : clientes) {

            try (PreparedStatement ps =
                    conexion.prepareStatement(actualizar)) {

                ps.setString(1, c.getNombre());
                ps.setString(2, c.getTelefono());
                ps.setString(3, c.getCorreo());
                ps.setString(4, c.getIdentificacion());

                if (ps.executeUpdate() == 0) {

                    try (PreparedStatement nuevo =
                            conexion.prepareStatement(insertar)) {

                        nuevo.setString(1, c.getIdentificacion());
                        nuevo.setString(2, c.getNombre());
                        nuevo.setString(3, c.getTelefono());
                        nuevo.setString(4, c.getCorreo());

                        nuevo.executeUpdate();
                    }
                }
            }
        }
    }

    private static void guardarProductos(
            Connection conexion,
            List<Articulo> productos) throws SQLException {

        String actualizar =
                "UPDATE PRODUCTOS SET DESCRIPCION=?, PRECIO=?, "
                + "EXISTENCIAS=? WHERE NOMBRE=? AND TIPO=?";

        String insertar =
                "INSERT INTO PRODUCTOS "
                + "(NOMBRE, DESCRIPCION, TIPO, PRECIO, EXISTENCIAS) "
                + "VALUES (?, ?, ?, ?, ?)";

        for (Articulo a : productos) {

            try (PreparedStatement ps =
                    conexion.prepareStatement(actualizar)) {

                ps.setString(1, a.getDescripcion());
                ps.setDouble(2, a.getPrecio());
                ps.setInt(3, a.getExistencias());
                ps.setString(4, a.getNombre());
                ps.setString(5, a.getTipo());

                if (ps.executeUpdate() == 0) {

                    try (PreparedStatement nuevo =
                            conexion.prepareStatement(insertar)) {

                        nuevo.setString(1, a.getNombre());
                        nuevo.setString(2, a.getDescripcion());
                        nuevo.setString(3, a.getTipo());
                        nuevo.setDouble(4, a.getPrecio());
                        nuevo.setInt(5, a.getExistencias());

                        nuevo.executeUpdate();
                    }
                }
            }
        }
    }

    public static Object[] cargar() throws IOException {

        List<Cliente> clientes = new ArrayList<>();
        List<Articulo> productos = new ArrayList<>();

        try (Connection conexion = ConexionBD.conectar()) {

            String consultaClientes =
                    "SELECT * FROM CLIENTES";

            try (PreparedStatement ps =
                    conexion.prepareStatement(consultaClientes);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    clientes.add(new Cliente(
                            rs.getString("IDENTIFICACION"),
                            rs.getString("NOMBRE"),
                            rs.getString("TELEFONO"),
                            rs.getString("CORREO")
                    ));
                }
            }

            String consultaProductos =
                    "SELECT * FROM PRODUCTOS";

            try (PreparedStatement ps =
                    conexion.prepareStatement(consultaProductos);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String tipo = rs.getString("TIPO");

                    Articulo producto;

                    if ("Eléctrico".equalsIgnoreCase(tipo)) {

                        producto = new ProductoElectrico(
                                rs.getString("NOMBRE"),
                                rs.getString("DESCRIPCION"),
                                rs.getDouble("PRECIO"),
                                rs.getInt("EXISTENCIAS")
                        );

                    } else {

                        producto = new ProductoGeneral(
                                rs.getString("NOMBRE"),
                                rs.getString("DESCRIPCION"),
                                rs.getDouble("PRECIO"),
                                rs.getInt("EXISTENCIAS")
                        );
                    }

                    productos.add(producto);
                }
            }

        } catch (SQLException ex) {

            throw new IOException(
                    "Error al cargar los datos desde Derby.", ex);
        }

        return new Object[]{clientes, productos};
    }
}
