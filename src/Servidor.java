import java.io.*;
import java.net.*;
import java.time.*;
import java.util.*;

public class Servidor {
    
    private double recaudacionDia = 0;
    private int contadorTickets = 0;

    private Parqueo parqueo;
    
    private ArrayList<Manejador> conectados = new ArrayList<>();
    
    public Servidor(int capacidad){
        this.parqueo = new Parqueo(capacidad);
    }

    public void iniciar(){
        try {
            ServerSocket servidor = new ServerSocket(8080);
            IO.println("EL SERVIDOR SE ENCUENTRA ACTIVO EN EL PUERTO: 8080" + " | CAPACIDAD " + parqueo.getCapacidad());
            
            while(true){
                Socket cliente = servidor.accept();

                Manejador manejador = new Manejador(cliente, this);
                synchronized (conectados){ 
                    conectados.add(manejador);
                }

                manejador.start();
            }
        } catch (IOException e){
            IO.println("HA OCURRIDO UN ERROR EN EL SERVIDOR: " + e.getMessage());
        }
    }

    private void entrada(Mensaje msj, Manejador origen){
        String numero = nuevoTicket();
        LocalDateTime horaEntrada = LocalDateTime.of(LocalDate.now(), msj.getHoraEntrada());

        Vehiculo vehiculo;

        if(msj.getTipoVehiculo().equals("MOTO")){
            vehiculo = new Moto(msj.getPlaca(), numero);
        } else {
            vehiculo = new Auto(msj.getPlaca(), numero);
        }

        TicketParqueo ticket = new TicketParqueo(numero, vehiculo, horaEntrada);

        try {
            parqueo.ingresarVehiculo(ticket);
            Mensaje resp = nuevoMensaje("ENTRADA_OK");
            resp.setTicket(ticket);
            origen.enviar(resp);

            IO.println("Entrada: " + vehiculo.getPlaca() + " Ticket " + numero);
            notificar(estadoActual());

            if(parqueo.getCuposDisponibles() == 0){
                notificar(nuevoMensaje("LLENO"));
            }


        } catch (ParqueoLlenoException e){
            error(origen, e.getMessage());
            notificar(nuevoMensaje("LLENO"));
        }
    }


    private void salida(Mensaje msj, Manejador origen){

        try{
            TicketParqueo ticket = parqueo.buscarTicket(msj.getIdTicket());

            if(ticket == null){
                throw new TicketExtraviadoException("Ticket no encontrado: " + msj.getIdTicket());
            }

            LocalDateTime hora = LocalDateTime.of(LocalDate.now(), msj.getHoraSalida());
            double monto = ticket.calcularMontoPagar(hora);

            if(parqueo.sacarVehiculo(ticket.getID()) == null){
                throw new TicketExtraviadoException("ESE TICKET YA FUE PAGADO: " + ticket.getID());
            }

            sumar(monto);

            Mensaje resp = nuevoMensaje("COBRO");
            resp.setTicket(ticket);
            resp.setMonto(monto);
            origen.enviar(resp);

            IO.println("Salida: ticket " + ticket.getID() + " cobraron RD$ " + monto);
            notificar(estadoActual());

            if(parqueo.getCuposDisponibles() == 1) {
                notificar(nuevoMensaje("DISPONIBLE"));
            }

        } catch (TicketExtraviadoException e){
            error(origen, e.getMessage());
        } catch (TiempoEstacionamientoInvalido e){
            error(origen, e.getMessage() + " La hora de salida debe ser mayor a la de entrada");
        }
    }

    public void procesar(Mensaje msj, Manejador origen){
        switch(msj.getTipo()){
            case "ENTRADA":
                entrada(msj, origen);
                break;
            case "SALIDA":
                salida(msj, origen);
                break;
            case "CIERRE":
                cierre(origen);
                break;
            default:
                IO.println(msj.getTipo());
        }
    }

    public synchronized String nuevoTicket(){
        contadorTickets++;
        return String.format("%04d", contadorTickets);
    }

    public synchronized void sumar(double monto){
        recaudacionDia += monto;
    }

    public synchronized double getTotal(){
        return recaudacionDia;
    }
        

    public Parqueo getParqueo(){
        return parqueo;
    }

    public void quitar(Manejador manejador){
        synchronized (conectados) {
            conectados.remove(manejador);
        }
    }

    private void error(Manejador destino, String texto){
        Mensaje msj = nuevoMensaje("ERROR");
        msj.setTexto(texto);
        destino.enviar(msj);
    }

    public Mensaje estadoActual(){
        Mensaje msj = nuevoMensaje("ACTUALIZACION");
        msj.setCapacidad(parqueo.getCuposDisponibles());
        msj.setMonto(getTotal());
        return msj;
    }

    public Mensaje nuevoMensaje(String tipo){
        Mensaje msj = new Mensaje();
        msj.setTipo(tipo);
        return msj;
    }

    public void notificar(Mensaje msj){
        synchronized(conectados){
            for(int i = 0; i < conectados.size(); i++){
                conectados.get(i).enviar(msj);
            }
        }
    }

    private void cierre(Manejador origen){
        try{
            double dia;
            synchronized(this){
                dia = recaudacionDia;
                try (Writer writer = new FileWriter("recaudacion.txt", true)) {
                    writer.write(String.format(Locale.ROOT, "%.2f%n", dia));
                }
                recaudacionDia = 0;
            }
            Mensaje resp = nuevoMensaje("CIERRE_OK");
            resp.setTexto("Recaudacion guardada: RD$" + String.format("%.2f", dia));
            origen.enviar(resp);
            
            notificar(estadoActual());
        } catch (IOException e){
            error(origen, "NO FUE POSIBLE GUARDAR EL ARCHIVO");
        }
    }

    public static void main(String[] args){
        int capacidad = 5;

        if(args.length > 0){
            capacidad = Integer.parseInt(args[0]);
        }

        Servidor servidor = new Servidor(capacidad);
        servidor.iniciar();
    }
}

class Manejador extends Thread {

        private Servidor servidor;
        private Socket cliente;

        private ObjectInputStream entrada;
        private ObjectOutputStream salida;

        public Manejador(Socket cliente, Servidor servidor) throws IOException {
            this.cliente = cliente;
            this.servidor = servidor;
            this.salida = new ObjectOutputStream(cliente.getOutputStream());
            salida.flush();
        }

        public void run(){
            try {
                entrada = new ObjectInputStream(cliente.getInputStream());
                IO.println("Cliente conectado");

                enviar(servidor.estadoActual());

                if(servidor.getParqueo().getCuposDisponibles() <= 0){
                    enviar(servidor.nuevoMensaje("LLENO"));
                }

                while(true){
                    Mensaje msj = (Mensaje) entrada.readObject();
                    servidor.procesar(msj, this);
                }

            } catch (Exception e){
                IO.println("EL CLIENTE SE HA DESCONECTADO!");
            } finally {
                servidor.quitar(this);
                try {
                    cliente.close();
                } catch (IOException ignored) {
                    // El socket ya está cerrado o no se pudo cerrar.
                }
            }
        }

        public synchronized void enviar(Mensaje msj){

            try{
                salida.writeObject(msj);
                salida.flush();
            } catch (IOException e){
                IO.println("HA OCURRIDO UN ERROR AL ENVIAR EL MENSAJE");
            }
        }

}