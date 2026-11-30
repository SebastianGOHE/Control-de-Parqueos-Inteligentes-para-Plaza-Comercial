import java.net.InetSocketAddress;
import java.net.Socket;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class Cliente {

    private ObjectInputStream entrada;
    private ObjectOutputStream salida;
    private Socket socket; 
    private ReceptorMsj receptor;

    public Cliente(ReceptorMsj receptor, String host, int puerto) throws IOException { 
        this.receptor = receptor;

        socket = new Socket();
        socket.connect(new InetSocketAddress(host, puerto), 2000);

        salida = new ObjectOutputStream(socket.getOutputStream());
        salida.flush();

        entrada = new ObjectInputStream(socket.getInputStream());

        escucharServidor(); 
    }

    private void escuchar() {
        try {
            while (true) {
                Mensaje msj = (Mensaje) entrada.readObject();
                receptor.recibirMensaje(msj); 
            }
        } catch (Exception e) {
            IO.println("LA CONEXION CON EL SERVIDOR HA FINALIZADO!");
        }
    }

    public void escucharServidor() {
        Thread hilo = new Thread(new Runnable() {
            public void run() {
                escuchar();
            }
        });
        hilo.setDaemon(true); 
        hilo.start();
    }

    public synchronized void enviar(Mensaje msj) throws IOException {
        salida.writeObject(msj);
        salida.flush();
    }

    public void cerrar() {
        try {
            if (socket != null) { 
                socket.close();
            }
        } catch (IOException e) {
            IO.println("ERROR!"); 
        }
    }
}