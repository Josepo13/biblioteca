package biblioteca.gui;

import biblioteca.avisos.AvisoObserver;
import biblioteca.avisos.EventoDisponibilidad;
import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/** ConcreteObserver: muestra el aviso en una ventana y lo agrega al registro de la pantalla. Vive en el paquete gui. */
public class AvisoVentana implements AvisoObserver {
    private final Component padre;
    private final JTextArea registro;

    public AvisoVentana(Component padre, JTextArea registro) {
        this.padre = padre;
        this.registro = registro;
    }

    @Override
    public void actualizar(EventoDisponibilidad evento) {
        String mensaje = evento.mensaje();
        SwingUtilities.invokeLater(() -> {
            registro.append("[AVISO] " + mensaje + "\n");
            JOptionPane.showMessageDialog(padre, mensaje, "Aviso de lista de espera", JOptionPane.INFORMATION_MESSAGE);
        });
    }
}
