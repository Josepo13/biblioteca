package biblioteca.servicios;

import java.time.LocalDate;

/** Fuente de la fecha actual. Permite probar y simular el paso de los días. */
public interface Reloj {
    LocalDate hoy();

    default void avanzar(int dias) {
        throw new UnsupportedOperationException("Este reloj no permite avanzar la fecha");
    }

    default void fijar(LocalDate fecha) {
    }
}
