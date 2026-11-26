package biblioteca.avisos;

import java.util.ArrayList;
import java.util.List;

/** ConcreteObserver: simula el envío de un correo guardándolo en una bandeja en memoria. */
public class AvisoCorreoSimulado implements AvisoObserver {
    private final List<String> bandeja = new ArrayList<>();

    @Override
    public void actualizar(EventoDisponibilidad evento) {
        bandeja.add("Para: " + evento.usuario().getId() + "@biblioteca.edu | " + evento.mensaje());
    }

    public List<String> bandeja() {
        return new ArrayList<>(bandeja);
    }
}
