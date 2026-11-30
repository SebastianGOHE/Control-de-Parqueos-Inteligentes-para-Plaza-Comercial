import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

class Interfaz {
    public static void main(String[] args) throws Exception {

        JFrame ventana = new JFrame("CONTROL PARQUEOS INTELIGENTE");
        ventana.setSize(500, 400);
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(3, 1, 10, 15));

        JButton registroEntrada = new JButton("Registro Entrada Vehiculo");
        JButton pagoParqueo = new JButton("Pagar Ticket");
        JButton panelGestion = new JButton("Panel de gestión");

        panel.add(registroEntrada);
        panel.add(pagoParqueo);
        panel.add(panelGestion);

        registroEntrada.addActionListener(e -> new InterfazRegistro());
        pagoParqueo.addActionListener(e -> new InterfazPago());
        panelGestion.addActionListener(e -> new InterfazPanelGestion());

        ventana.add(panel);
        ventana.setVisible(true);

    }
}