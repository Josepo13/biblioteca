package biblioteca.modelo;

import java.time.LocalDate;

public class Multa {
    private final int id;
    private final Usuario usuario;
    private final String codigoRecurso;
    private final int diasRetraso;
    private final int monto;
    private final LocalDate fecha;
    private boolean pagada;

    public Multa(int id, Usuario usuario, String codigoRecurso, int diasRetraso, int monto, LocalDate fecha) {
        this.id = id;
        this.usuario = usuario;
        this.codigoRecurso = codigoRecurso;
        this.diasRetraso = diasRetraso;
        this.monto = monto;
        this.fecha = fecha;
    }

    public int getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public String getCodigoRecurso() { return codigoRecurso; }
    public int getDiasRetraso() { return diasRetraso; }
    public int getMonto() { return monto; }
    public LocalDate getFecha() { return fecha; }
    public boolean isPagada() { return pagada; }
    public void marcarPagada() { pagada = true; }
    public void restaurarPagada(boolean pagada) { this.pagada = pagada; }
}
