import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class InterfazRegistro implements ReceptorMsj { 
    private JFrame ventana;
    private JRadioButton rbAuto;
    private JRadioButton rbMoto;
    private JTextField campoPlaca;
    private JTextField campoHoraEntrada;
    private JLabel etiquetaCupos;
    private JLabel etiquetaBarrera;
    private JButton btnSensor;
    private JButton btnCapacidad;
    private Cliente cliente; 
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("H:mm").withResolverStyle(ResolverStyle.STRICT); 

    public InterfazRegistro() {

        ventana = new JFrame("DISPENSADOR DE ENTRADA");
        ventana.setSize(450, 500);
        ventana.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        ventana.setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(8, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel etiqueta = new JLabel("REGISTRO DE VEHICULO", SwingConstants.CENTER);
        rbAuto = new JRadioButton("AUTO", true);
        rbMoto = new JRadioButton("MOTO");

        ButtonGroup grupoVehiculo = new ButtonGroup();
        grupoVehiculo.add(rbAuto);
        grupoVehiculo.add(rbMoto);

        JPanel panelTipo = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        panelTipo.add(rbAuto);
        panelTipo.add(rbMoto);

        JPanel panelPlaca = new JPanel(new GridLayout(1, 2, 10, 10));
        panelPlaca.add(new JLabel("PLACA: "));
        campoPlaca = new JTextField();
        panelPlaca.add(campoPlaca);

        JPanel panelHora = new JPanel(new GridLayout(1, 2, 10, 10));
        panelHora.add(new JLabel("HORA DE ENTRADA (HH:MM): "));
        campoHoraEntrada = new JTextField();
        panelHora.add(campoHoraEntrada);

        etiquetaCupos = new JLabel("CUPOS DISPONIBLES: ", SwingConstants.LEFT);
        etiquetaBarrera = new JLabel("BARRERA CERRADA", SwingConstants.LEFT);

        btnSensor = new JButton("SENSOR DE ENTRADA");

        btnCapacidad = new JButton("MODIFICAR CAPACIDAD DEL PARQUEO");
        btnCapacidad.addActionListener(e -> cambiarCapacidad());

        btnSensor.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (btnSensor.isEnabled()) {
                    etiquetaBarrera.setText("EL VEHICULO SE ENCUENTRA SOBRE EL SENSOR");
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (btnSensor.isEnabled() && btnSensor.contains(e.getPoint())) {
                    registrarEntrada();
                }
            }
        });

        panel.add(etiqueta);
        panel.add(panelTipo);
        panel.add(panelPlaca);
        panel.add(panelHora);
        panel.add(etiquetaCupos);
        panel.add(etiquetaBarrera);
        panel.add(btnSensor);
        panel.add(btnCapacidad);

        ventana.add(panel);

        ventana.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (cliente != null) {
                    cliente.cerrar();
                }
            }
        });

        try {
            cliente = new Cliente(this, "localhost", 8080);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "NO SE PUDO CONECTAR AL SERVIDOR CENTRAL! VERIFIQUE QUE EL SERVIDOR ESTE INICIADO.");
            ventana.dispose();
            return;
        }

        ventana.setVisible(true);
    }

    private void cambiarCapacidad() {

        String texto = JOptionPane.showInputDialog(ventana,
                "NUEVA CAPACIDAD DEL PARQUEO:", "CAMBIAR CAPACIDAD",
                JOptionPane.QUESTION_MESSAGE);

        if (texto == null) {
            return;
        }

        try {
            int nueva = Integer.parseInt(texto.trim());

            Mensaje mensaje = new Mensaje();
            mensaje.setTipo("CAPACIDAD");
            mensaje.setCapacidad(nueva);

            cliente.enviar(mensaje);

        } catch (NumberFormatException E) {
            JOptionPane.showMessageDialog(ventana, "ESCRIBA UN NUMERO ENTERO VALIDO!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(ventana, "ERROR ENVIANDO AL SERVIDOR!");
        }
    }

    private void registrarEntrada() {

        String placa = campoPlaca.getText().trim().toUpperCase();

        if (placa.isEmpty()) {
            JOptionPane.showMessageDialog(ventana, "ESCRIBA LA PLACA DEL VEHICULO!");
            etiquetaBarrera.setText("BARRERA CERRADA");
            campoPlaca.requestFocus();
            return;
        }

        try {
            LocalTime horaEntrada = LocalTime.parse(campoHoraEntrada.getText().trim(), FORMATO_HORA);

            String tipoVehiculo = "AUTO";
            if (rbMoto.isSelected()) {
                tipoVehiculo = "MOTO";
            }

            Mensaje mensaje = new Mensaje();
            mensaje.setTipo("ENTRADA");
            mensaje.setPlaca(placa);
            mensaje.setTipoVehiculo(tipoVehiculo);
            mensaje.setHoraEntrada(horaEntrada);

            cliente.enviar(mensaje);

        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(ventana, "ESCRIBA UNA HORA VALIDA EN FORMATO HH:MM!");
            etiquetaBarrera.setText("BARRERA CERRADA");
            campoHoraEntrada.requestFocus();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(ventana, "ERROR ENVIANDO AL SERVIDOR!");
        }
    }

    @Override
    public void recibirMensaje(Mensaje mensaje) {

        SwingUtilities.invokeLater(() -> {

            String tipo = mensaje.getTipo();

            if (tipo.equals("ENTRADA_OK")) {
                TicketParqueo ticket = mensaje.getTicket();
                etiquetaBarrera.setText("BARRERA ABIERTA");

                JOptionPane.showMessageDialog(ventana,"TICKET No. " + ticket.getID()+ "\nTIPO: " + ticket.getVehiculo().getTipo()+ "\nPLACA: " 
                + ticket.getVehiculo().getPlaca()+ "\nHORA DE ENTRADA: " + ticket.getHoraEntrada(),
                "REGISTRO DE ENTRADA", JOptionPane.INFORMATION_MESSAGE);

                campoPlaca.setText("");
                campoHoraEntrada.setText("");
                if (btnSensor.isEnabled()) { 
                    etiquetaBarrera.setText("BARRERA CERRADA");
                }

            } else if (tipo.equals("LLENO")) {
                etiquetaBarrera.setText("PARQUEO LLENO - BARRERA BLOQUEADA");
                btnSensor.setEnabled(false);
            } else if (tipo.equals("DISPONIBLE")) { 
                etiquetaBarrera.setText("BARRERA CERRADA");
                btnSensor.setEnabled(true);
            } else if (tipo.equals("ACTUALIZACION")) {
                etiquetaCupos.setText("CUPOS DISPONIBLES: " + mensaje.getCuposDisp());
            } else if (tipo.equals("ERROR")) {
                etiquetaBarrera.setText("BARRERA CERRADA");
                JOptionPane.showMessageDialog(ventana, mensaje.getTexto(),"ERROR DE ENTRADA", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}