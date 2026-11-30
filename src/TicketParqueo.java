import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;

class TicketParqueo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String idTicket;
    private Vehiculo vehiculo;
    private LocalDateTime horaEntrada;


    public TicketParqueo(String id, Vehiculo vehiculo, LocalDateTime horaEntrada){
        this.idTicket = id;
        this.vehiculo = vehiculo;
        this.horaEntrada = horaEntrada;
    }

    public String getID(){
        return idTicket;
    }

    public String getHoraEntrada(){
        return horaEntrada.toLocalTime().toString();
    }

    public Vehiculo getVehiculo(){
        return vehiculo;
    }

    public double calcularMontoPagar(LocalDateTime horaSalida) throws TiempoEstacionamientoInvalido{
        Tarifa tarifa = new Tarifa();
        return tarifa.calcularTarifa(vehiculo, horaEntrada, horaSalida);
    }

}