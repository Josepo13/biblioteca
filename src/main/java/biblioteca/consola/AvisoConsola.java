package biblioteca.consola;

import biblioteca.avisos.AvisoObserver;
import biblioteca.avisos.EventoDisponibilidad;
import java.io.PrintStream;

/** ConcreteObserver: muestra el aviso en la consola. Vive en el paquete de la consola para que el núcleo no la conozca. */
public class AvisoConsola implements AvisoObserver {
    private final PrintStream salida;

    public AvisoConsola(PrintStream salida) {
        this.salida = salida;
    }

    @Override
    public void actualizar(EventoDisponibilidad evento) {
        salida.println("  >> [AVISO] " + evento.mensaje());
    }
}
