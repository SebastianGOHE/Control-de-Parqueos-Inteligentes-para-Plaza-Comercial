import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;

class Parqueo {

    private int capacidad;
    private ArrayList<TicketParqueo> vehiculosParqueados;
    private int cuposDisponibles;

    public Parqueo(int capacidad){
        this.capacidad = capacidad;
        this.cuposDisponibles = capacidad;

        vehiculosParqueados = new ArrayList<>();
    }

    public synchronized void ingresarVehiculo(TicketParqueo ticket) throws ParqueoLlenoException, PlacaDuplicadaException {

        String placa = ticket.getVehiculo().getPlaca();
        for(TicketParqueo t : vehiculosParqueados){
            if(t.getVehiculo().getPlaca().equalsIgnoreCase(placa)){
                throw new PlacaDuplicadaException("LA PLACA " + placa + " YA ESTA DENTRO DEL PARQUEO (TICKET " + t.getID() + ")!");
            }
        }

        if(cuposDisponibles <= 0){
            throw new ParqueoLlenoException("EL PARQUE SE ENCUENTRA LLENO ACTUALMENTE!!");
        }

        vehiculosParqueados.add(ticket);
        cuposDisponibles--;
    }

    public synchronized TicketParqueo sacarVehiculo(String idTicket){

        for(TicketParqueo ticket : vehiculosParqueados){

            if(ticket.getID().equals(idTicket)){
                vehiculosParqueados.remove(ticket);
                cuposDisponibles++;
                return ticket;
            }
        }

        return null;
    }

    public synchronized int getCuposDisponibles(){
        return cuposDisponibles;
    }

    public synchronized int getCapacidad(){
        return capacidad;
    }

    public synchronized void cambiarCapacidad(int nuevaCapacidad){
        int ocupados = vehiculosParqueados.size();

        if(nuevaCapacidad <= 0){
            throw new IllegalArgumentException("LA CAPACIDAD DEBE SER MAYOR A 0");
        }
        if(nuevaCapacidad < ocupados){
            throw new IllegalArgumentException("HAY " + ocupados + " VEHICULOS DENTRO, LA CAPACIDAD NO PUEDE SER MENOR");
        }

        capacidad = nuevaCapacidad;
        cuposDisponibles = nuevaCapacidad - ocupados;
    }

    public synchronized int getVehiculoEstacionados(){
        return vehiculosParqueados.size();
    }

    public synchronized TicketParqueo buscarTicket(String idTicket){
        for(TicketParqueo ticket : vehiculosParqueados){
            if(ticket.getID().equals(idTicket)){
                return ticket;
            }
        }
        return null;
    }

}