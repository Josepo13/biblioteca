package biblioteca.avisos;

/** Patrón Observer, rol Observer: cada medio de aviso implementa esta interfaz (RF-14, RF-16). */
public interface AvisoObserver {
    void actualizar(EventoDisponibilidad evento);
}
