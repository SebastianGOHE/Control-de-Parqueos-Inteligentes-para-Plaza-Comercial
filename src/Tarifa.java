import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;

class Tarifa {

    public double calcularTarifa(Vehiculo vehiculo, LocalDateTime horaEntrada, LocalDateTime horaSalida) throws TiempoEstacionamientoInvalido{

        Duration tiempoTranscurrido = Duration.between(horaEntrada, horaSalida);

        long minutos = tiempoTranscurrido.toMinutes();

        if(minutos <= 0){
            throw new TiempoEstacionamientoInvalido("Tiempo de estacionamiento inválido!");
        }

        long cantHoras = (minutos + 59) / 60;

        return vehiculo.calcularTarifa(cantHoras);
    }
} 
    
