
package com.fidecompro;

import java.io.*;
import java.math.BigDecimal;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ServidorFidecompro {

    private static final int PUERTO = 5001;

    public static void main(String[] args) {

        System.out.println("Iniciando servidor Fidecompro...");

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {

            System.out.println(
                    "Servidor activo en el puerto " + PUERTO);

            while (true) {

                Socket conexion = servidor.accept();

                System.out.println("Nueva conexión recibida.");

                Thread hilo = new Thread(
                        () -> atenderCliente(conexion));

                hilo.start();
            }

        } catch (IOException ex) {

            System.out.println(
                    "Error en el servidor: " + ex.getMessage());
        }
    }

    // =====================================
    // ATENDER CONEXIONES
    // =====================================

    private static void atenderCliente(Socket socket) {

        try (Socket cliente = socket) {

            ObjectOutputStream salida =
                    new ObjectOutputStream(cliente.getOutputStream());

            salida.flush();

            ObjectInputStream entrada =
                    new ObjectInputStream(cliente.getInputStream());

            Object recibido = entrada.readObject();

            RespuestaFidecompro respuesta;

            if (recibido instanceof SolicitudFidecompro) {

                SolicitudFidecompro solicitud =
                        (SolicitudFidecompro) recibido;

                System.out.println(
                        "Operación recibida: "
                        + solicitud.getOperacion());

                respuesta = procesarSolicitud(solicitud);

            } else {

                respuesta = new RespuestaFidecompro(
                        false, "Solicitud no válida.", null);
            }

            salida.writeObject(respuesta);
            salida.flush();

            System.out.println("Respuesta enviada al cliente.");

        } catch (IOException | ClassNotFoundException ex) {

            System.out.println(
                    "Error atendiendo cliente: " + ex.getMessage());
        }
    }

    // =====================================
    // PROCESAR SOLICITUDES
    // =====================================

    @SuppressWarnings("unchecked")
    private static RespuestaFidecompro procesarSolicitud(
            SolicitudFidecompro solicitud) {

        try {

            String operacion = solicitud.getOperacion();

            if ("PING".equals(operacion)) {

                return new RespuestaFidecompro(
                        true, "SERVIDOR FIDECOMPRO ACTIVO", null);
            }

            // CONSULTAR SIGUIENTE NÚMERO DE FACTURA.

            if ("SIGUIENTE_NUMERO_FACTURA".equals(operacion)) {

                return consultarSiguienteNumeroFactura();
            }

            // GUARDAR FACTURA.

            if ("GUARDAR_FACTURA".equals(operacion)) {

                return guardarFactura(solicitud);
            }

            Object[] datos = Almacenamiento.cargar();

            List<Cliente> clientes =
                    (List<Cliente>) datos[0];

            List<Articulo> productos =
                    (List<Articulo>) datos[1];

            switch (operacion) {

                case "LISTAR_CLIENTES":

                    return new RespuestaFidecompro(
                            true,
                            "Clientes consultados correctamente.",
                            clientes);

                case "LISTAR_PRODUCTOS":

                    return new RespuestaFidecompro(
                            true,
                            "Productos consultados correctamente.",
                            productos);

                case "REGISTRAR_CLIENTE":

                    String id = solicitud.getIdentificacion();
                    String nombre = solicitud.getNombre();

                    if (id == null || id.trim().isEmpty()
                            || nombre == null || nombre.trim().isEmpty()) {

                        return new RespuestaFidecompro(
                                false,
                                "Complete los datos del cliente.",
                                null);
                    }

                    for (Cliente c : clientes) {

                        if (c.getIdentificacion().equals(id.trim())) {

                            return new RespuestaFidecompro(
                                    false,
                                    "El cliente ya existe.",
                                    null);
                        }
                    }

                    Cliente nuevoCliente = new Cliente(
                            id.trim(),
                            nombre.trim(),
                            solicitud.getTelefono(),
                            solicitud.getCorreo());

                    clientes.add(nuevoCliente);

                    Almacenamiento.guardar(clientes, productos);

                    return new RespuestaFidecompro(
                            true,
                            "Cliente registrado correctamente.",
                            null);

                case "REGISTRAR_PRODUCTO":

                    String nombreProducto = solicitud.getNombre();
                    String tipo = solicitud.getTipo();

                    if (nombreProducto == null
                            || nombreProducto.trim().isEmpty()
                            || tipo == null
                            || solicitud.getPrecio() <= 0
                            || solicitud.getExistencias() < 0) {

                        return new RespuestaFidecompro(
                                false,
                                "Datos del producto inválidos.",
                                null);
                    }

                    for (Articulo a : productos) {

                        if (a.getNombre().equalsIgnoreCase(
                                nombreProducto.trim())
                                && a.getTipo().equalsIgnoreCase(tipo)) {

                            return new RespuestaFidecompro(
                                    false,
                                    "El producto ya existe.",
                                    null);
                        }
                    }

                    Articulo nuevoProducto;

                    if ("Eléctrico".equalsIgnoreCase(tipo)) {

                        nuevoProducto = new ProductoElectrico(
                                nombreProducto.trim(),
                                solicitud.getDescripcion(),
                                solicitud.getPrecio(),
                                solicitud.getExistencias());

                    } else if ("General".equalsIgnoreCase(tipo)) {

                        nuevoProducto = new ProductoGeneral(
                                nombreProducto.trim(),
                                solicitud.getDescripcion(),
                                solicitud.getPrecio(),
                                solicitud.getExistencias());

                    } else {

                        return new RespuestaFidecompro(
                                false,
                                "Tipo de producto no válido.",
                                null);
                    }

                    productos.add(nuevoProducto);

                    Almacenamiento.guardar(clientes, productos);

                    return new RespuestaFidecompro(
                            true,
                            "Producto registrado correctamente.",
                            null);

                default:

                    return new RespuestaFidecompro(
                            false,
                            "Operación no reconocida.",
                            null);
            }

        } catch (Exception ex) {

            return new RespuestaFidecompro(
                    false,
                    "Error al procesar la solicitud: "
                    + ex.getMessage(),
                    null);
        }
    }

    // =====================================
    // CONSULTAR SIGUIENTE NÚMERO DE FACTURA
    // =====================================

    private static RespuestaFidecompro consultarSiguienteNumeroFactura() {

        String sql =
                "SELECT COALESCE(MAX(NUMERO), 0) + 1 AS SIGUIENTE "
                + "FROM FACTURAS";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                int siguiente = rs.getInt("SIGUIENTE");

                System.out.println(
                        "Siguiente número de factura: " + siguiente);

                return new RespuestaFidecompro(
                        true,
                        "Número de factura consultado correctamente.",
                        siguiente);
            }

            return new RespuestaFidecompro(
                    false,
                    "No se pudo obtener el número de factura.",
                    null);

        } catch (SQLException ex) {

            return new RespuestaFidecompro(
                    false,
                    "Error consultando el número de factura: "
                    + ex.getMessage(),
                    null);
        }
    }

    // =====================================
    // GUARDAR FACTURA EN DERBY
    // =====================================

    private static RespuestaFidecompro guardarFactura(
            SolicitudFidecompro solicitud) {

        List<SolicitudFidecompro.DetalleSolicitud> detalles =
                solicitud.getDetalles();

        if (solicitud.getNumeroFactura() <= 0
                || solicitud.getIdentificacion() == null
                || detalles == null
                || detalles.isEmpty()) {

            return new RespuestaFidecompro(
                    false,
                    "Los datos de la factura están incompletos.",
                    null);
        }

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                int numero = solicitud.getNumeroFactura();

                String identificacion =
                        solicitud.getIdentificacion();

                // Comprobar cliente.

                String consultaCliente =
                        "SELECT IDENTIFICACION FROM CLIENTES "
                        + "WHERE IDENTIFICACION = ?";

                try (PreparedStatement ps =
                        conexion.prepareStatement(consultaCliente)) {

                    ps.setString(1, identificacion);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {

                            throw new SQLException(
                                    "El cliente seleccionado no existe.");
                        }
                    }
                }

                // Comprobar número de factura.

                String consultaFactura =
                        "SELECT NUMERO FROM FACTURAS WHERE NUMERO = ?";

                try (PreparedStatement ps =
                        conexion.prepareStatement(consultaFactura)) {

                    ps.setInt(1, numero);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {

                            throw new SQLException(
                                    "El número de factura ya existe.");
                        }
                    }
                }

                BigDecimal totalCalculado = BigDecimal.ZERO;

                List<BigDecimal> precios = new ArrayList<>();
                List<BigDecimal> importes = new ArrayList<>();

                String consultaProducto =
                        "SELECT PRECIO FROM PRODUCTOS "
                        + "WHERE NOMBRE = ? AND TIPO = ?";

                String actualizarInventario =
                        "UPDATE PRODUCTOS "
                        + "SET EXISTENCIAS = EXISTENCIAS - ? "
                        + "WHERE NOMBRE = ? AND TIPO = ? "
                        + "AND EXISTENCIAS >= ?";

                // Validar productos y actualizar existencias.

                try (PreparedStatement psProducto =
                        conexion.prepareStatement(consultaProducto);

                     PreparedStatement psInventario =
                        conexion.prepareStatement(actualizarInventario)) {

                    for (SolicitudFidecompro.DetalleSolicitud detalle
                            : detalles) {

                        if (detalle.getNombreProducto() == null
                                || detalle.getTipoProducto() == null
                                || detalle.getCantidad() <= 0) {

                            throw new SQLException(
                                    "Hay un detalle de factura inválido.");
                        }

                        psProducto.setString(
                                1, detalle.getNombreProducto());

                        psProducto.setString(
                                2, detalle.getTipoProducto());

                        BigDecimal precio;

                        try (ResultSet rs = psProducto.executeQuery()) {

                            if (!rs.next()) {

                                throw new SQLException(
                                        "Producto no encontrado: "
                                        + detalle.getNombreProducto());
                            }

                            precio = rs.getBigDecimal("PRECIO");
                        }

                        BigDecimal precioEnviado =
                                BigDecimal.valueOf(
                                        detalle.getPrecioUnitario());

                        if (precio.compareTo(precioEnviado) != 0) {

                            throw new SQLException(
                                    "El precio cambió para el producto "
                                    + detalle.getNombreProducto());
                        }

                        BigDecimal importe =
                                precio.multiply(
                                        BigDecimal.valueOf(
                                                detalle.getCantidad()));

                        totalCalculado =
                                totalCalculado.add(importe);

                        precios.add(precio);
                        importes.add(importe);

                        psInventario.setInt(
                                1, detalle.getCantidad());

                        psInventario.setString(
                                2, detalle.getNombreProducto());

                        psInventario.setString(
                                3, detalle.getTipoProducto());

                        psInventario.setInt(
                                4, detalle.getCantidad());

                        int filas = psInventario.executeUpdate();

                        if (filas != 1) {

                            throw new SQLException(
                                    "Existencias insuficientes para: "
                                    + detalle.getNombreProducto());
                        }
                    }
                }

                // Comprobar total.

                BigDecimal totalEnviado =
                        BigDecimal.valueOf(solicitud.getTotal());

                if (totalCalculado.compareTo(totalEnviado) != 0) {

                    throw new SQLException(
                            "El total de la factura no coincide.");
                }

                // Insertar factura.

                String insertarFactura =
                        "INSERT INTO FACTURAS "
                        + "(NUMERO, FECHA, "
                        + "IDENTIFICACION_CLIENTE, TOTAL) "
                        + "VALUES (?, ?, ?, ?)";

                try (PreparedStatement ps =
                        conexion.prepareStatement(insertarFactura)) {

                    ps.setInt(1, numero);
                    ps.setDate(2, Date.valueOf(LocalDate.now()));
                    ps.setString(3, identificacion);
                    ps.setBigDecimal(4, totalCalculado);

                    ps.executeUpdate();
                }

                // Insertar detalles.

                String insertarDetalle =
                        "INSERT INTO DETALLES_FACTURA "
                        + "(NUMERO_FACTURA, PRODUCTO_NOMBRE, "
                        + "TIPO_PRODUCTO, CANTIDAD, "
                        + "PRECIO_UNITARIO, IMPORTE) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";

                try (PreparedStatement ps =
                        conexion.prepareStatement(insertarDetalle)) {

                    for (int i = 0; i < detalles.size(); i++) {

                        SolicitudFidecompro.DetalleSolicitud detalle =
                                detalles.get(i);

                        ps.setInt(1, numero);
                        ps.setString(2, detalle.getNombreProducto());
                        ps.setString(3, detalle.getTipoProducto());
                        ps.setInt(4, detalle.getCantidad());
                        ps.setBigDecimal(5, precios.get(i));
                        ps.setBigDecimal(6, importes.get(i));

                        ps.executeUpdate();
                    }
                }

                conexion.commit();

                System.out.println(
                        "Factura " + numero
                        + " guardada correctamente en Derby.");

                return new RespuestaFidecompro(
                        true,
                        "Factura registrada correctamente en el servidor.",
                        numero);

            } catch (Exception ex) {

                conexion.rollback();

                System.out.println(
                        "Error en factura. Se revirtieron los cambios: "
                        + ex.getMessage());

                return new RespuestaFidecompro(
                        false,
                        "No se pudo guardar la factura: "
                        + ex.getMessage(),
                        null);
            }

        } catch (SQLException ex) {

            return new RespuestaFidecompro(
                    false,
                    "Error de conexión con Derby: "
                    + ex.getMessage(),
                    null);
        }
    }
}
