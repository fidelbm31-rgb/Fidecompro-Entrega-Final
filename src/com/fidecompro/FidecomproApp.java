
package com.fidecompro;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FidecomproApp extends JFrame {

    private List<Cliente> clientes = new ArrayList<>();
    private List<Articulo> productos = new ArrayList<>();

    private JComboBox<Cliente> comboClientesFactura;
    private JComboBox<Articulo> comboProductosFactura;

    private DefaultTableModel modeloClientes =
            new DefaultTableModel(
                    new String[]{
                        "Identificación", "Nombre",
                        "Teléfono", "Correo"
                    }, 0);

    private DefaultTableModel modeloProductos =
            new DefaultTableModel(
                    new String[]{
                        "Nombre", "Tipo",
                        "Precio", "Existencias"
                    }, 0);

    private DefaultTableModel modeloInventario =
            new DefaultTableModel(
                    new String[]{
                        "Producto", "Tipo",
                        "Precio", "Existencias"
                    }, 0);

    public FidecomproApp() {

        setTitle("Fidecompro - Sistema de facturación");
        setSize(850, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        cargarDatos();
        construirInterfaz();
    }

    // =====================================
    // CONSTRUIR INTERFAZ
    // =====================================

    private void construirInterfaz() {

        JTabbedPane pestanas = new JTabbedPane();

        pestanas.addTab("Clientes", panelClientes());
        pestanas.addTab("Productos", panelProductos());
        pestanas.addTab("Facturación", panelFacturacion());
        pestanas.addTab("Inventario", panelInventario());

        add(pestanas);
    }

    // =====================================
    // PANEL DE CLIENTES
    // =====================================

    private JPanel panelClientes() {

        JPanel panel = new JPanel(new BorderLayout());

        JPanel formulario =
                new JPanel(new GridLayout(2, 4, 5, 5));

        JTextField id = new JTextField();
        JTextField nombre = new JTextField();
        JTextField telefono = new JTextField();
        JTextField correo = new JTextField();

        formulario.add(new JLabel("Identificación"));
        formulario.add(new JLabel("Nombre"));
        formulario.add(new JLabel("Teléfono"));
        formulario.add(new JLabel("Correo"));

        formulario.add(id);
        formulario.add(nombre);
        formulario.add(telefono);
        formulario.add(correo);

        JButton guardar = new JButton("Registrar cliente");

        guardar.addActionListener(e -> {

            String identificacion = id.getText().trim();
            String nombreCliente = nombre.getText().trim();

            if (identificacion.isEmpty()
                    || nombreCliente.isEmpty()) {

                aviso("Complete la identificación y el nombre.");
                return;
            }

            for (Cliente c : clientes) {

                if (c.getIdentificacion().equals(identificacion)) {

                    aviso("El cliente ya existe.");
                    return;
                }
            }

            try {

                SolicitudFidecompro solicitud =
                        new SolicitudFidecompro("REGISTRAR_CLIENTE");

                solicitud.setIdentificacion(identificacion);
                solicitud.setNombre(nombreCliente);
                solicitud.setTelefono(telefono.getText().trim());
                solicitud.setCorreo(correo.getText().trim());

                RespuestaFidecompro respuesta =
                        ClienteFidecompro.enviarSolicitud(solicitud);

                if (!respuesta.isExitoso()) {

                    aviso(respuesta.getMensaje());
                    return;
                }

                Cliente cliente = new Cliente(
                        identificacion,
                        nombreCliente,
                        telefono.getText().trim(),
                        correo.getText().trim());

                clientes.add(cliente);

                modeloClientes.addRow(new Object[]{
                    cliente.getIdentificacion(),
                    cliente.getNombre(),
                    cliente.getTelefono(),
                    cliente.getCorreo()
                });

                if (comboClientesFactura != null) {
                    comboClientesFactura.addItem(cliente);
                }

                id.setText("");
                nombre.setText("");
                telefono.setText("");
                correo.setText("");

                aviso(respuesta.getMensaje());

            } catch (IOException | ClassNotFoundException ex) {

                aviso("Error de comunicación con el servidor: "
                        + ex.getMessage());
            }
        });

        panel.add(formulario, BorderLayout.NORTH);

        panel.add(
                new JScrollPane(new JTable(modeloClientes)),
                BorderLayout.CENTER);

        panel.add(guardar, BorderLayout.SOUTH);

        return panel;
    }

    // =====================================
    // PANEL DE PRODUCTOS
    // =====================================

    private JPanel panelProductos() {

        JPanel panel = new JPanel(new BorderLayout());

        JPanel formulario =
                new JPanel(new GridLayout(2, 5, 5, 5));

        JTextField nombre = new JTextField();
        JTextField descripcion = new JTextField();
        JTextField precio = new JTextField();
        JTextField existencias = new JTextField();

        JComboBox<String> tipo = new JComboBox<>(
                new String[]{"General", "Eléctrico"});

        formulario.add(new JLabel("Nombre"));
        formulario.add(new JLabel("Descripción"));
        formulario.add(new JLabel("Tipo"));
        formulario.add(new JLabel("Precio"));
        formulario.add(new JLabel("Existencias"));

        formulario.add(nombre);
        formulario.add(descripcion);
        formulario.add(tipo);
        formulario.add(precio);
        formulario.add(existencias);

        JButton guardar = new JButton("Registrar producto");

        guardar.addActionListener(e -> {

            try {

                String n = nombre.getText().trim();
                String d = descripcion.getText().trim();
                String t = (String) tipo.getSelectedItem();

                double p = Double.parseDouble(
                        precio.getText().trim());

                int ex = Integer.parseInt(
                        existencias.getText().trim());

                if (n.isEmpty() || p <= 0 || ex < 0) {

                    aviso("Revise los datos del producto.");
                    return;
                }

                for (Articulo a : productos) {

                    if (a.getNombre().equalsIgnoreCase(n)
                            && a.getTipo().equalsIgnoreCase(t)) {

                        aviso("El producto ya existe.");
                        return;
                    }
                }

                SolicitudFidecompro solicitud =
                        new SolicitudFidecompro("REGISTRAR_PRODUCTO");

                solicitud.setNombre(n);
                solicitud.setDescripcion(d);
                solicitud.setTipo(t);
                solicitud.setPrecio(p);
                solicitud.setExistencias(ex);

                RespuestaFidecompro respuesta =
                        ClienteFidecompro.enviarSolicitud(solicitud);

                if (!respuesta.isExitoso()) {

                    aviso(respuesta.getMensaje());
                    return;
                }

                Articulo producto;

                if ("Eléctrico".equalsIgnoreCase(t)) {

                    producto = new ProductoElectrico(n, d, p, ex);

                } else {

                    producto = new ProductoGeneral(n, d, p, ex);
                }

                productos.add(producto);

                actualizarTablas();

                if (comboProductosFactura != null) {
                    comboProductosFactura.addItem(producto);
                }

                nombre.setText("");
                descripcion.setText("");
                precio.setText("");
                existencias.setText("");

                aviso(respuesta.getMensaje());

            } catch (NumberFormatException ex) {

                aviso("Ingrese un precio y existencias válidos.");

            } catch (IOException | ClassNotFoundException ex) {

                aviso("Error de comunicación con el servidor: "
                        + ex.getMessage());
            }
        });

        panel.add(formulario, BorderLayout.NORTH);

        panel.add(
                new JScrollPane(new JTable(modeloProductos)),
                BorderLayout.CENTER);

        panel.add(guardar, BorderLayout.SOUTH);

        return panel;
    }

    // =====================================
    // PANEL DE FACTURACIÓN
    // =====================================

    private JPanel panelFacturacion() {

        JPanel panel = new JPanel(new BorderLayout());

        JPanel superior = new JPanel(new GridLayout(2, 2));

        JComboBox<Cliente> cliente = new JComboBox<>();
        JComboBox<Articulo> producto = new JComboBox<>();

        comboClientesFactura = cliente;
        comboProductosFactura = producto;

        JTextField cantidad = new JTextField("1");

        JButton agregar = new JButton("Agregar producto");

        superior.add(new JLabel("Cliente"));
        superior.add(new JLabel("Producto"));
        superior.add(cliente);
        superior.add(producto);

        for (Cliente c : clientes) {
            cliente.addItem(c);
        }

        for (Articulo a : productos) {
            producto.addItem(a);
        }

        DefaultListModel<String> modelo =
                new DefaultListModel<>();

        List<DetalleFactura> detallesFactura =
                new ArrayList<>();

        JList<String> lista = new JList<>(modelo);

        JLabel total = new JLabel("Total: ₡0.00");

        JButton generar = new JButton("Generar factura");

        double[] montoTotal = {0.0};

        // AGREGAR PRODUCTOS.

        agregar.addActionListener(e -> {

            try {

                Cliente c = (Cliente) cliente.getSelectedItem();
                Articulo a = (Articulo) producto.getSelectedItem();

                int cant = Integer.parseInt(
                        cantidad.getText().trim());

                if (c == null || a == null) {

                    aviso("Seleccione un cliente y un producto.");
                    return;
                }

                int cantidadReservada = 0;

                for (DetalleFactura detalle : detallesFactura) {

                    if (detalle.getProducto() == a) {
                        cantidadReservada += detalle.getCantidad();
                    }
                }

                int disponible =
                        a.getExistencias() - cantidadReservada;

                if (cant <= 0 || cant > disponible) {

                    aviso("Cantidad inválida o existencias insuficientes.");
                    return;
                }

                double subtotal = a.getPrecio() * cant;

                DetalleFactura detalle =
                        new DetalleFactura(a, cant);

                detallesFactura.add(detalle);

                modelo.addElement(
                        a.getNombre() + " x " + cant
                        + " = ₡" + String.format(
                                Locale.US, "%,.2f", subtotal));

                montoTotal[0] += subtotal;

                total.setText(
                        "Total: ₡" + String.format(
                                Locale.US, "%,.2f", montoTotal[0]));

            } catch (NumberFormatException ex) {

                aviso("Ingrese una cantidad válida.");
            }
        });

        // GENERAR FACTURA MEDIANTE EL SERVIDOR.

        generar.addActionListener(e -> {

            if (cliente.getSelectedItem() == null
                    || detallesFactura.isEmpty()) {

                aviso("Seleccione un cliente y agregue productos.");
                return;
            }

            try {

                Cliente c = (Cliente) cliente.getSelectedItem();

                // Consultar el número mediante el servidor.
                int numeroActual = obtenerSiguienteNumeroFactura();

                LocalDate fecha = LocalDate.now();

                SolicitudFidecompro solicitud =
                        new SolicitudFidecompro("GUARDAR_FACTURA");

                solicitud.setNumeroFactura(numeroActual);
                solicitud.setIdentificacion(c.getIdentificacion());

                double totalRedondeado =
                        Math.round(montoTotal[0] * 100.0) / 100.0;

                solicitud.setTotal(totalRedondeado);

                StringBuilder contenido = new StringBuilder();

                contenido.append("================================\n");
                contenido.append("          FIDECOMPRO\n");
                contenido.append("             FACTURA\n");
                contenido.append("================================\n\n");

                contenido.append("Número: ")
                        .append(numeroActual).append("\n");

                contenido.append("Fecha: ")
                        .append(fecha).append("\n");

                contenido.append("Cliente: ")
                        .append(c.getNombre()).append("\n");

                contenido.append("Identificación: ")
                        .append(c.getIdentificacion()).append("\n\n");

                contenido.append("--------------------------------\n");
                contenido.append("PRODUCTOS\n");
                contenido.append("--------------------------------\n");

                // Preparar los detalles para enviar al servidor.

                for (DetalleFactura detalle : detallesFactura) {

                    Articulo a = detalle.getProducto();

                    solicitud.agregarDetalle(
                            new SolicitudFidecompro.DetalleSolicitud(
                                    a.getNombre(),
                                    a.getTipo(),
                                    detalle.getCantidad(),
                                    a.getPrecio(),
                                    detalle.getImporte()
                            )
                    );

                    contenido.append(a.getNombre())
                            .append(" x ")
                            .append(detalle.getCantidad())
                            .append(" = ₡")
                            .append(String.format(
                                    Locale.US, "%,.2f",
                                    detalle.getImporte()))
                            .append("\n");
                }

                contenido.append("--------------------------------\n");

                contenido.append("TOTAL A PAGAR: ₡")
                        .append(String.format(
                                Locale.US, "%,.2f", totalRedondeado))
                        .append("\n");

                contenido.append("================================\n");
                contenido.append("       Gracias por su compra\n");

                // Enviar factura al servidor.

                RespuestaFidecompro respuesta =
                        ClienteFidecompro.enviarSolicitud(solicitud);

                if (!respuesta.isExitoso()) {

                    aviso(respuesta.getMensaje());
                    return;
                }

                // Generar archivo físico.

                boolean archivoCreado = false;

                try {

                    File carpeta = new File("facturas");

                    if (!carpeta.exists() && !carpeta.mkdirs()) {

                        throw new IOException(
                                "No se pudo crear la carpeta de facturas.");
                    }

                    File archivo = new File(
                            carpeta,
                            "Factura_" + numeroActual + ".txt");

                    try (PrintWriter salida =
                            new PrintWriter(new FileWriter(archivo))) {

                        salida.print(contenido.toString());
                    }

                    archivoCreado = true;

                } catch (IOException ex) {

                    aviso("La factura se guardó en Derby, pero no se "
                            + "pudo crear el archivo: " + ex.getMessage());
                }

                // Actualizar las existencias en memoria.

                for (DetalleFactura detalle : detallesFactura) {

                    Articulo a = detalle.getProducto();

                    a.setExistencias(
                            a.getExistencias() - detalle.getCantidad());
                }

                actualizarTablas();

                // Mostrar factura.

                JTextArea textoFactura = new JTextArea(
                        contenido.toString(), 18, 35);

                textoFactura.setEditable(false);

                textoFactura.setFont(
                        new Font("Monospaced", Font.PLAIN, 13));

                JScrollPane desplazamiento =
                        new JScrollPane(textoFactura);

                JOptionPane.showMessageDialog(
                        this,
                        desplazamiento,
                        "Factura guardada correctamente",
                        JOptionPane.INFORMATION_MESSAGE);

                int imprimir = JOptionPane.showConfirmDialog(
                        this,
                        "¿Desea imprimir esta factura?",
                        "Imprimir factura",
                        JOptionPane.YES_NO_OPTION);

                if (imprimir == JOptionPane.YES_OPTION) {
                    textoFactura.print();
                }

                // Reiniciar factura.

                modelo.clear();
                detallesFactura.clear();

                montoTotal[0] = 0.0;

                total.setText("Total: ₡0.00");

                if (archivoCreado) {

                    aviso("Factura registrada correctamente en Derby "
                            + "y archivo físico generado.");

                } else {

                    aviso("Factura registrada correctamente en Derby.");
                }

            } catch (IOException | ClassNotFoundException ex) {

                aviso("Error de comunicación con el servidor: "
                        + ex.getMessage());

            } catch (java.awt.print.PrinterException ex) {

                aviso("Error al imprimir: " + ex.getMessage());
            }
        });

        JPanel centro = new JPanel(new BorderLayout());

        centro.add(new JScrollPane(lista), BorderLayout.CENTER);
        centro.add(agregar, BorderLayout.SOUTH);

        JPanel inferior = new JPanel();

        inferior.add(new JLabel("Cantidad:"));
        inferior.add(cantidad);
        inferior.add(total);
        inferior.add(generar);

        panel.add(superior, BorderLayout.NORTH);
        panel.add(centro, BorderLayout.CENTER);
        panel.add(inferior, BorderLayout.SOUTH);

        return panel;
    }

    // =====================================
    // CONSULTAR SIGUIENTE NÚMERO EN EL SERVIDOR
    // =====================================

    private int obtenerSiguienteNumeroFactura()
            throws IOException, ClassNotFoundException {

        SolicitudFidecompro solicitud =
                new SolicitudFidecompro("SIGUIENTE_NUMERO_FACTURA");

        RespuestaFidecompro respuesta =
                ClienteFidecompro.enviarSolicitud(solicitud);

        if (!respuesta.isExitoso()) {

            throw new IOException(respuesta.getMensaje());
        }

        Object datos = respuesta.getDatos();

        if (!(datos instanceof Integer)) {

            throw new IOException(
                    "El servidor devolvió un número de factura inválido.");
        }

        return (Integer) datos;
    }

    // =====================================
    // PANEL DE INVENTARIO
    // =====================================

    private JPanel panelInventario() {

        JPanel panel = new JPanel(new BorderLayout());

        panel.add(
                new JLabel("Inventario de productos",
                        SwingConstants.CENTER),
                BorderLayout.NORTH);

        panel.add(
                new JScrollPane(new JTable(modeloInventario)),
                BorderLayout.CENTER);

        return panel;
    }

    // =====================================
    // ACTUALIZAR TABLAS
    // =====================================

    private void actualizarTablas() {

        modeloProductos.setRowCount(0);
        modeloInventario.setRowCount(0);

        for (Articulo a : productos) {

            Object[] fila = {
                a.getNombre(),
                a.getTipo(),
                "₡" + String.format(
                        Locale.US, "%,.2f", a.getPrecio()),
                a.getExistencias()
            };

            modeloProductos.addRow(fila);
            modeloInventario.addRow(fila);
        }
    }

    // =====================================
    // CARGAR DATOS DESDE EL SERVIDOR
    // =====================================

    private void cargarDatos() {

        try {

            SolicitudFidecompro solicitudClientes =
                    new SolicitudFidecompro("LISTAR_CLIENTES");

            RespuestaFidecompro respuestaClientes =
                    ClienteFidecompro.enviarSolicitud(solicitudClientes);

            if (!respuestaClientes.isExitoso()) {

                throw new IOException(
                        respuestaClientes.getMensaje());
            }

            clientes = convertirLista(
                    respuestaClientes.getDatos(), Cliente.class);

            SolicitudFidecompro solicitudProductos =
                    new SolicitudFidecompro("LISTAR_PRODUCTOS");

            RespuestaFidecompro respuestaProductos =
                    ClienteFidecompro.enviarSolicitud(solicitudProductos);

            if (!respuestaProductos.isExitoso()) {

                throw new IOException(
                        respuestaProductos.getMensaje());
            }

            productos = convertirLista(
                    respuestaProductos.getDatos(), Articulo.class);

            // Cargar clientes en la tabla.

            modeloClientes.setRowCount(0);

            for (Cliente c : clientes) {

                modeloClientes.addRow(new Object[]{
                    c.getIdentificacion(),
                    c.getNombre(),
                    c.getTelefono(),
                    c.getCorreo()
                });
            }

            actualizarTablas();

            System.out.println(
                    "Clientes y productos cargados desde el servidor.");

        } catch (IOException | ClassNotFoundException ex) {

            clientes = new ArrayList<>();
            productos = new ArrayList<>();

            modeloClientes.setRowCount(0);

            actualizarTablas();

            JOptionPane.showMessageDialog(
                    null,
                    "No se pudieron cargar los datos del servidor.\n"
                    + "Compruebe que esté ejecutándose.\n\n"
                    + ex.getMessage(),
                    "Error de conexión",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =====================================
    // CONVERTIR LISTAS RECIBIDAS
    // =====================================

    private static <T> List<T> convertirLista(
            Object datos, Class<T> tipo) throws IOException {

        if (!(datos instanceof List<?>)) {

            throw new IOException(
                    "El servidor no devolvió una lista válida.");
        }

        List<T> resultado = new ArrayList<>();

        for (Object elemento : (List<?>) datos) {

            if (!tipo.isInstance(elemento)) {

                throw new IOException(
                        "Los datos recibidos no tienen el formato esperado.");
            }

            resultado.add(tipo.cast(elemento));
        }

        return resultado;
    }

    // =====================================
    // MENSAJES
    // =====================================

    private void aviso(String mensaje) {

        JOptionPane.showMessageDialog(this, mensaje);
    }

    // =====================================
    // INICIO DE SESIÓN
    // =====================================

    private static boolean iniciarSesion() {

        JTextField usuario = new JTextField();

        JPasswordField clave = new JPasswordField();

        Object[] campos = {
            "Usuario:", usuario,
            "Contraseña:", clave
        };

        int resultado = JOptionPane.showConfirmDialog(
                null,
                campos,
                "Ingreso a Fidecompro",
                JOptionPane.OK_CANCEL_OPTION);

        if (resultado != JOptionPane.OK_OPTION) {
            return false;
        }

        Usuario u = new Usuario("admin", "1234");

        return u.validar(
                usuario.getText(),
                new String(clave.getPassword()));
    }

    // =====================================
    // MÉTODO PRINCIPAL
    // =====================================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            if (iniciarSesion()) {

                new FidecomproApp().setVisible(true);

            } else {

                JOptionPane.showMessageDialog(
                        null,
                        "Credenciales incorrectas o ingreso cancelado.");
            }
        });
    }
}
