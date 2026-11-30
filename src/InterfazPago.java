import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class InterfazPago implements ReceptorMsj {

    private JFrame ventana;
    private JTextField campoTicket;
    private JTextField campoHoraSalida;
    private JLabel etiquetaTotal;
    private JLabel etiquetaCupos;
    private Cliente cliente;

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("H:mm").withResolverStyle(ResolverStyle.STRICT); 
    public InterfazPago() {

        ventana = new JFrame("CAJERO DE SALIDA");
        ventana.setSize(500, 400);
        ventana.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        ventana.setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(6, 1, 10, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel etiqueta = new JLabel("PAGO DE TICKET", SwingConstants.CENTER);

        JPanel panelTicket = new JPanel(new GridLayout(1, 2, 10, 10));
        panelTicket.add(new JLabel("NUMERO DE TICKET: "));
        campoTicket = new JTextField();
        panelTicket.add(campoTicket);

        JPanel panelHora = new JPanel(new GridLayout(1, 2, 10, 10));
        panelHora.add(new JLabel("HORA DE SALIDA (FORMATO HH:MM): "));
        campoHoraSalida = new JTextField();
        panelHora.add(campoHoraSalida);

        etiquetaTotal = new JLabel("TOTAL A PAGAR: RD$ ", SwingConstants.LEFT);

        etiquetaCupos = new JLabel("CUPOS DISPONIBLES: ", SwingConstants.LEFT);

        JButton cobrar = new JButton("COBRAR TICKET");
        JButton limpiar = new JButton("LIMPIAR");

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        panelBotones.add(cobrar);
        panelBotones.add(limpiar);

        campoTicket.addActionListener(e -> campoHoraSalida.requestFocus());
        campoHoraSalida.addActionListener(e -> cobrar.doClick());

        cobrar.addActionListener(e -> {

            String idTicket = campoTicket.getText().trim();

            if (idTicket.isEmpty()) {
                JOptionPane.showMessageDialog(ventana, "ESCRIBA EL NUMERO DE TICKET!");
                campoTicket.requestFocus();
                return;
            }

            try {
                LocalTime horaS = LocalTime.parse(campoHoraSalida.getText().trim(), FORMATO_HORA);

                Mensaje mensaje = new Mensaje();
                mensaje.setTipo("SALIDA");
                mensaje.setIdTicket(idTicket);
                mensaje.setHoraSalida(horaS);

                cliente.enviar(mensaje);

            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(ventana, "ESCRIBA UNA HORA VALIDA EN FORMATO HH:MM!");
                campoHoraSalida.requestFocus();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(ventana, "ERROR ENVIANDO AL SERVIDOR!");
            }
        });

        limpiar.addActionListener(e -> {
            campoTicket.setText("");
            campoHoraSalida.setText("");
            etiquetaTotal.setText("TOTAL A PAGAR: RD$ 0.00");
            campoTicket.requestFocus();
        });

        panel.add(etiqueta);
        panel.add(panelTicket);
        panel.add(panelHora);
        panel.add(etiquetaTotal);
        panel.add(etiquetaCupos);
        panel.add(panelBotones);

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
            JOptionPane.showMessageDialog(null, "NO SE PUDO CONECTAR AL SERVIDOR CENTRAL!\nVERIFIQUE QUE EL SERVIDOR ESTE INICIADO.");
            ventana.dispose();
            return;
        }

        ventana.setVisible(true);
    }

    private void mostrarRecibo(Mensaje mensaje) {

        TicketParqueo ticket = mensaje.getTicket();
        String total = String.format("%.2f", mensaje.getMonto());

        etiquetaTotal.setText("TOTAL A PAGAR: RD$ " + total);

        JOptionPane.showMessageDialog(ventana,"TICKET No. " + ticket.getID()+ "\nPLACA: " + ticket.getVehiculo().getPlaca()
        + "\nTIPO: " + ticket.getVehiculo().getTipo()+ "\nH.ENTRADA: " + ticket.getHoraEntrada()+ "\nH.SALIDA: " + campoHoraSalida.getText().trim()+ "\n\nTOTAL A PAGAR: RD$ " + total,
        "RECIBO DE PAGO", JOptionPane.INFORMATION_MESSAGE);

        campoTicket.setText("");
        campoHoraSalida.setText("");
        campoTicket.requestFocus();
    }
    @Override
    public void recibirMensaje(Mensaje mensaje) {

        SwingUtilities.invokeLater(() -> {

            String tipo = mensaje.getTipo();

            if (tipo.equals("COBRO")) {
                mostrarRecibo(mensaje);

            } else if (tipo.equals("ACTUALIZACION")) {
                etiquetaCupos.setText("CUPOS DISPONIBLES: " + mensaje.getCuposDisp());

            } else if (tipo.equals("ERROR")) {
                JOptionPane.showMessageDialog(ventana, mensaje.getTexto(), "SE PRODUJO UN ERROR DE COBRO", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}