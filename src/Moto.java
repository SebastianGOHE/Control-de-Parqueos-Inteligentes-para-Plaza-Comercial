import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;

class Moto extends Vehiculo {

    private double montoBase = 100.0;
    private double precioHora = 50.0;

    public Moto(String placa, String numeroTicket){
        super(placa, numeroTicket);
    }

    @Override
    public double calcularTarifa(double horas){
        return montoBase + (precioHora * horas);
    }

    @Override
    public String getTipo(){
        return "MOTO";
    }

}