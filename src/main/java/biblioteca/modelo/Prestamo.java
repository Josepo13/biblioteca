package biblioteca.modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Prestamo {
    private final int id;
    private final Usuario usuario;
    private final Recurso recurso;
    private final LocalDate fechaPrestamo;
    private LocalDate vencimiento;
    private int renovaciones;
    private LocalDate fechaDevolucion;

    public Prestamo(int id, Usuario usuario, Recurso recurso, LocalDate fechaPrestamo, LocalDate vencimiento) {
        this.id = id;
        this.usuario = usuario;
        this.recurso = recurso;
        this.fechaPrestamo = fechaPrestamo;
        this.vencimiento = vencimiento;
    }

    public int getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Recurso getRecurso() { return recurso; }
    public LocalDate getFechaPrestamo() { return fechaPrestamo; }
    public LocalDate getVencimiento() { return vencimiento; }
    public int getRenovaciones() { return renovaciones; }
    public LocalDate getFechaDevolucion() { return fechaDevolucion; }
    public boolean isVigente() { return fechaDevolucion == null; }

    public void renovar(int dias) {
        vencimiento = vencimiento.plusDays(dias);
        renovaciones++;
    }

    public void cerrar(LocalDate fecha) {
        fechaDevolucion = fecha;
    }

    /** Días de retraso respecto a la fecha dada (0 si no hay retraso). */
    public int diasRetraso(LocalDate hoy) {
        long dias = ChronoUnit.DAYS.between(vencimiento, hoy);
        return dias > 0 ? (int) dias : 0;
    }

    /** Restaura el estado desde un archivo. */
    public void restaurar(int renovaciones, LocalDate fechaDevolucion) {
        this.renovaciones = renovaciones;
        this.fechaDevolucion = fechaDevolucion;
    }
}
