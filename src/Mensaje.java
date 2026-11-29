import java.io.Serializable;
import java.time.LocalTime;

public class Mensaje implements Serializable {

    private String placa;
    private String tipoVehiculo;
    private LocalTime horaEntrada;
    private LocalTime horaSalida;

    private String idTicket;
    private String tipo;
    private String msj = "";

    private TicketParqueo ticket;
    private double monto;

    private int cuposDisponibles;
    private int capacidad;
    private double recaudado;

    private static final long serialVersionUID = 1L;

    public String getIdTicket() {
        return idTicket;
    }

    public void setIdTicket(String idTicket) {
        this.idTicket = idTicket;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getTipoVehiculo() {
        return tipoVehiculo;
    }

    public void setTipoVehiculo(String tipoVehiculo) {
        this.tipoVehiculo = tipoVehiculo;
    }

    public LocalTime getHoraEntrada() {
        return horaEntrada;
    }

    public void setHoraEntrada(LocalTime horaEntrada) {
        this.horaEntrada = horaEntrada;
    }

    public LocalTime getHoraSalida() {
        return horaSalida;
    }

    public void setHoraSalida(LocalTime horaSalida) {
        this.horaSalida = horaSalida;
    }

    public String getTexto() {
        return msj;
    }

    public void setTexto(String texto) {
        this.msj = texto;
    }

    public String getMsj() {
        return msj;
    }

    public void setMsj(String msj) {
        this.msj = msj;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public void Msj(String tipo) {
        this.tipo = tipo;
    }

    public void setTicket(TicketParqueo ticket) {
        this.ticket = ticket;
    }

    public TicketParqueo getTicket() {
        return ticket;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public int getCuposDisp() {
        return cuposDisponibles;
    }

    public void setCuposDisp(int cuposDisponibles) {
        this.cuposDisponibles = cuposDisponibles;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        this.capacidad = capacidad;
    }

    public double getRecaudado() {
        return recaudado;
    }

    public void setRecaudado(double recaudado) {
        this.recaudado = recaudado;
    }
}
