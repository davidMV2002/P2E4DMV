package ns.dam.p2e4dmv;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Punto de entrada para mostrar la lista de participantes. */
public class P2E4DMV {

    public static void main(String[] args) {
        // Creamos la ventana en el hilo de eventos de Swing.
        SwingUtilities.invokeLater(() -> {
            JFrame ventana = new JFrame("Participantes");
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setContentPane(new PanelParticipantes());
            ventana.pack();
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);
        });
    }
}
