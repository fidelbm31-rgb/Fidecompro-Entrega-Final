
package com.fidecompro;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClienteFidecompro {

    private static final String SERVIDOR = "localhost";
    private static final int PUERTO = 5001;

    public static RespuestaFidecompro enviarSolicitud(
            SolicitudFidecompro solicitud)
            throws IOException, ClassNotFoundException {

        try (Socket socket = new Socket(SERVIDOR, PUERTO)) {

            ObjectOutputStream salida =
                    new ObjectOutputStream(socket.getOutputStream());

            salida.flush();

            salida.writeObject(solicitud);
            salida.flush();

            ObjectInputStream entrada =
                    new ObjectInputStream(socket.getInputStream());

            Object respuesta = entrada.readObject();

            if (!(respuesta instanceof RespuestaFidecompro)) {

                throw new IOException(
                        "El servidor devolvió una respuesta inválida.");
            }

            return (RespuestaFidecompro) respuesta;
        }
    }

    public static void main(String[] args) {

        try {

            SolicitudFidecompro solicitud =
                    new SolicitudFidecompro("PING");

            RespuestaFidecompro respuesta =
                    enviarSolicitud(solicitud);

            System.out.println(respuesta.getMensaje());

        } catch (IOException | ClassNotFoundException ex) {

            System.out.println(
                    "Error de conexión: " + ex.getMessage());
        }
    }
}
