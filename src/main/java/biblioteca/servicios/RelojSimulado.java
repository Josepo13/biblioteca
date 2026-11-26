package biblioteca.servicios;

import java.time.LocalDate;

/** Reloj que arranca en una fecha y avanza solo cuando se le ordena (útil para mostrar multas en la sustentación). */
public class RelojSimulado implements Reloj {
    private LocalDate fecha;

    public RelojSimulado(LocalDate inicio) { this.fecha = inicio; }

    @Override public LocalDate hoy() { return fecha; }

    @Override
    public void avanzar(int dias) {
        if (dias < 0) throw new IllegalArgumentException("Los días a avanzar no pueden ser negativos");
        fecha = fecha.plusDays(dias);
    }

    @Override public void fijar(LocalDate nueva) { fecha = nueva; }
}
