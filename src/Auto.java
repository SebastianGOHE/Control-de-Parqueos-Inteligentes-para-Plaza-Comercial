import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;

class Auto extends Vehiculo {

    private double montoBase = 100.0;
    private double precioHora = 75.0;

    public Auto(String placa, String numeroTicket){
        super(placa, numeroTicket);
    }

    @Override
    public double calcularTarifa(double horas){
        return montoBase + (precioHora * horas);
    }

    @Override
    public String getTipo(){
        return "AUTO";
    }
}