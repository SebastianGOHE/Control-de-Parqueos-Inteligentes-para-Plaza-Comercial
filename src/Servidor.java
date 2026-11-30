import java.io.*;
import java.net.*;
import java.time.*;
import java.util.*;

public class Servidor {

    private static final int PUERTO = 8080;

    private double recaudacionDia = 0;
    private int contadorTickets = 0;

    private Parqueo parqueo;

    private ArrayList<Manejador> conectados = new ArrayList<>();

    public Servidor(int capacidad){
        this.parqueo = new Parqueo(capacidad);
    }

    public void iniciar(){
        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("EL SERVIDOR SE ENCUENTRA ACTIVO EN EL PUERTO: " + PUERTO);

            while(true){
                try { 
                    Socket cliente = servidor.accept();

                    Manejador manejador = new Manejador(cliente, this);
                    synchronized (conectados){
                        conectados.add(manejador);
                    }

                    manejador.start();
                } catch (IOException e){
                    System.out.println("ERROR CON UN CLIENTE: " + e.getMessage());
                }
            }
        } catch (IOException e){
            System.out.println("HA OCURRIDO UN ERROR EN EL SERVIDOR: " + e.getMessage());
        }
    }

    private void entrada(Mensaje msj, Manejador origen){

        if(msj.getHoraEntrada() == null || msj.getTipoVehiculo() == null || msj.getPlaca() == null){
            error(origen, "DATOS DE ENTRADA INCOMPLETOS");
            return;
        }

        String placa = msj.getPlaca().trim().toUpperCase();              
        String tipoVehiculo = msj.getTipoVehiculo().trim().toUpperCase(); 

        if(placa.isEmpty()){ 
            error(origen, "ESCRIBA LA PLACA DEL VEHICULO!");
            return;
        }

        if(!tipoVehiculo.equals("AUTO") && !tipoVehiculo.equals("MOTO")){ 
            error(origen, "TIPO DE VEHICULO INVALIDO: " + msj.getTipoVehiculo());
            return;
        }

        LocalDateTime horaEntrada = LocalDateTime.of(LocalDate.now(), msj.getHoraEntrada());
        TicketParqueo ticket;

        try {
            synchronized(this){ 
                String numero = nuevoTicket();

                Vehiculo vehiculo;
                if(tipoVehiculo.equals("MOTO")){
                    vehiculo = new Moto(placa, numero);
                } else {
                    vehiculo = new Auto(placa, numero);
                }

                ticket = new TicketParqueo(numero, vehiculo, horaEntrada);

                try {
                    parqueo.ingresarVehiculo(ticket);
                } catch (ParqueoLlenoException | PlacaDuplicadaException e){
                    contadorTickets--;
                    throw e;
                }
            }

            Mensaje resp = nuevoMensaje("ENTRADA_OK");
            resp.setTicket(ticket);
            origen.enviar(resp);

            System.out.println("Entrada: " + placa + " Ticket " + ticket.getID());
            notificar(estadoActual());

            if(parqueo.getCuposDisponibles() == 0){
                notificar(nuevoMensaje("LLENO"));
            }

        } catch (PlacaDuplicadaException e){ 
            error(origen, e.getMessage());
        } catch (ParqueoLlenoException e){
            error(origen, e.getMessage());
            notificar(nuevoMensaje("LLENO"));
        }
    }


    private void salida(Mensaje msj, Manejador origen){

        if(msj.getIdTicket() == null || msj.getHoraSalida() == null){
            error(origen, "DATOS DE SALIDA INCOMPLETOS");
            return;
        }

        String idTicket = msj.getIdTicket().trim();
        if(idTicket.matches("\\d{1,4}")){ 
            idTicket = String.format("%04d", Integer.parseInt(idTicket));
        }

        try{
            TicketParqueo ticket = parqueo.buscarTicket(idTicket);

            if(ticket == null){
                throw new TicketExtraviadoException("Ticket no encontrado: " + idTicket);
            }

            LocalDateTime hora = LocalDateTime.of(LocalDate.now(), msj.getHoraSalida());
            double monto = ticket.calcularMontoPagar(hora);

            boolean estabaLleno = parqueo.getCuposDisponibles() <= 0; 

            if(parqueo.sacarVehiculo(ticket.getID()) == null){
                throw new TicketExtraviadoException("ESE TICKET YA FUE PAGADO: " + ticket.getID());
            }

            sumar(monto);

            Mensaje resp = nuevoMensaje("COBRO");
            resp.setTicket(ticket);
            resp.setMonto(monto);
            origen.enviar(resp);

            System.out.println("Salida: ticket " + ticket.getID() + " cobraron RD$ " + monto);
            notificar(estadoActual());

            if(estabaLleno){ 
                notificar(nuevoMensaje("DISPONIBLE"));
            }

        } catch (TicketExtraviadoException e){
            error(origen, e.getMessage());
        } catch (TiempoEstacionamientoInvalido e){
            error(origen, e.getMessage() + " La hora de salida debe ser mayor a la de entrada"); 
        }
    }

    public void procesar(Mensaje msj, Manejador origen){

        if(msj.getTipo() == null){ 
            return;
        }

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
            case "CAPACIDAD":
                cambiarCapacidad(msj, origen);
                break;
            default:
                System.out.println(msj.getTipo());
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
        msj.setCapacidad(parqueo.getCapacidad());         
        msj.setCuposDisp(parqueo.getCuposDisponibles());   
        msj.setRecaudado(getTotal());                      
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

    private void cambiarCapacidad(Mensaje msj, Manejador origen){
        try {
            parqueo.cambiarCapacidad(msj.getCapacidad());
        } catch (IllegalArgumentException e){
            error(origen, e.getMessage());
            return;
        }

        System.out.println("Nueva capacidad: " + parqueo.getCapacidad());
        notificar(estadoActual());

        if(parqueo.getCuposDisponibles() == 0){
            notificar(nuevoMensaje("LLENO"));
        } else {
            notificar(nuevoMensaje("DISPONIBLE"));
        }
    }

    private void cierre(Manejador origen){
        try{
            double dia;
            synchronized(this){
                dia = recaudacionDia;
                RecaudacionDia.GuardarArchivo(dia); 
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
        int capacidad = 10;

        if(args.length > 0){
            try { 
                capacidad = Integer.parseInt(args[0]);
            } catch (NumberFormatException e){
                System.out.println("CAPACIDAD INVALIDA: " + args[0]);
                return;
            }
        }

        if(capacidad <= 0){ 
            System.out.println("LA CAPACIDAD DEBE SER MAYOR A 0");
            return;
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
            System.out.println("Cliente conectado");

            enviar(servidor.estadoActual());

            if(servidor.getParqueo().getCuposDisponibles() <= 0){
                enviar(servidor.nuevoMensaje("LLENO"));
            }

            while(true){
                Mensaje msj = (Mensaje) entrada.readObject();
                try { 
                    servidor.procesar(msj, this);
                } catch (RuntimeException e){
                    Mensaje error = servidor.nuevoMensaje("ERROR");
                    error.setTexto("ERROR INTERNO DEL SERVIDOR");
                    enviar(error);
                }
            }

        } catch (Exception e){
            System.out.println("EL CLIENTE SE HA DESCONECTADO!");
        } finally {
            servidor.quitar(this);
            try {
                cliente.close();
            } catch (IOException ignored) {
            }
        }
    }

    public synchronized void enviar(Mensaje msj){

        try{
            salida.reset(); 
            salida.writeObject(msj);
            salida.flush();
        } catch (IOException e){
            System.out.println("HA OCURRIDO UN ERROR AL ENVIAR EL MENSAJE");
        }
    }

}