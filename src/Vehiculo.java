import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;

abstract class Vehiculo implements Serializable {

    private static final long serialVersionUID = 1L;
    private String placa;
    private String numeroTicket;

    public Vehiculo(String placa, String numeroTicket){
        this.placa = placa;
        this.numeroTicket = numeroTicket;
    }

    public String getPlaca(){
        return placa;
    }

    public String getNumeroTicket(){
        return numeroTicket;
    }

    public abstract double calcularTarifa(double horas);
    public abstract String getTipo();

}