import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class InterfazPanelGestion implements ReceptorMsj {
    private JFrame ventana;
    private JLabel etiquetaEstado;
    private JLabel etiquetaCapacidad;
    private JLabel etiquetaOcupados;
    private JLabel etiquetaCupos;
    private JLabel lblRecaudacion;
    private Cliente cliente;

    public InterfazPanelGestion() {
        ventana = new JFrame("DASHBOARD");
        ventana.setSize(450, 400);
        ventana.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        ventana.setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(6, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel etiqueta = new JLabel("ESTADO DEL PARQUEO", SwingConstants.CENTER);

        etiquetaEstado = new JLabel("ESTADO: DISPONIBLE", SwingConstants.CENTER);
        etiquetaCapacidad = new JLabel("CAPACIDAD TOTAL: ", SwingConstants.CENTER);
        etiquetaOcupados = new JLabel("VEHICULOS ESTACIONADOS: ", SwingConstants.CENTER);
        etiquetaCupos = new JLabel("CUPOS DISPONIBLES: ", SwingConstants.CENTER);
        lblRecaudacion = new JLabel("RECAUDACION DEL DIA: RD$ 0.00", SwingConstants.CENTER);

        panel.add(etiqueta);
        panel.add(etiquetaEstado);
        panel.add(etiquetaCapacidad);
        panel.add(etiquetaOcupados);
        panel.add(etiquetaCupos);
        panel.add(lblRecaudacion);

        JButton cierre = new JButton("GUARDAR RECAUDACION");
        cierre.addActionListener(e -> {
            int opcion = JOptionPane.showConfirmDialog(ventana,
                    "Guardar la recaudacion del dia?",
                    "CIERRE DE DIA", JOptionPane.YES_NO_OPTION);
            if (opcion == JOptionPane.YES_OPTION) {
                try {
                    Mensaje mensaje = new Mensaje();
                    mensaje.setTipo("CIERRE"); 
                    cliente.enviar(mensaje);
                } catch (Exception E) {
                    JOptionPane.showMessageDialog(ventana, "ERROR ENVIANDO AL SERVIDOR!");
                }
            }
        });

        ventana.add(panel, BorderLayout.CENTER);
        ventana.add(cierre, BorderLayout.SOUTH);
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
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,"NO SE PUDO CONECTAR AL SERVIDOR CENTRAL! VERIFIQUE QUE EL SERVIDOR ESTE INICIADO.");
            ventana.dispose();
            return;
        }

        ventana.setVisible(true);
    }

    @Override
    public void recibirMensaje(Mensaje mensaje) {
        SwingUtilities.invokeLater(() -> {
            String tipo = mensaje.getTipo();

            if (tipo.equals("ACTUALIZACION")) {
                int capacidad = mensaje.getCapacidad();  
                int cupos = mensaje.getCuposDisp();
                double recaudacion = mensaje.getRecaudado();

                etiquetaCapacidad.setText("CAPACIDAD TOTAL: " + capacidad);
                etiquetaOcupados.setText("VEHICULOS ESTACIONADOS: " + (capacidad - cupos));
                etiquetaCupos.setText("CUPOS DISPONIBLES: " + cupos);
                lblRecaudacion.setText("RECAUDACION DEL DIA: RD$ "+ String.format("%.2f", recaudacion));

            } else if (tipo.equals("LLENO")) {
                etiquetaEstado.setText("ESTADO: LLENO");

            } else if (tipo.equals("DISPONIBLE")) {
                etiquetaEstado.setText("ESTADO: DISPONIBLE");

            } else if (tipo.equals("CIERRE_OK") || tipo.equals("ERROR")) {
                JOptionPane.showMessageDialog(ventana, mensaje.getTexto());
            }
        });
    }
}