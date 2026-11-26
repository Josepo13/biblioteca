package biblioteca.modelo;

import java.time.LocalDate;

/** Producto del patrón Factory Method. Cada tipo define su plazo y su límite de renovaciones (RF-06). */
public abstract class Recurso {
    private final String codigo;
    private final String titulo;
    private final String autor;
    private final String categoria;
    private final String detalle;
    private boolean disponible = true;
    private String reservadoPara;
    private LocalDate reservadoHasta;

    protected Recurso(DatosRecurso datos) {
        this.codigo = datos.codigo().trim();
        this.titulo = datos.titulo().trim();
        this.autor = datos.autor() == null ? "" : datos.autor().trim();
        this.categoria = datos.categoria() == null ? "" : datos.categoria().trim();
        this.detalle = datos.detalle() == null ? "" : datos.detalle().trim();
    }

    public abstract TipoRecurso tipo();

    public abstract int plazoPrestamoDias();

    public abstract int maxRenovaciones();

    /** Nombre del dato propio del tipo: editorial, edición o marca. */
    public abstract String etiquetaDetalle();

    public String getCodigo() { return codigo; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public String getCategoria() { return categoria; }
    public String getDetalle() { return detalle; }
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
    public String getReservadoPara() { return reservadoPara; }
    public LocalDate getReservadoHasta() { return reservadoHasta; }

    public void reservar(String usuarioId, LocalDate hasta) {
        this.reservadoPara = usuarioId;
        this.reservadoHasta = hasta;
    }

    public void liberarReserva() {
        this.reservadoPara = null;
        this.reservadoHasta = null;
    }

    @Override
    public String toString() {
        return tipo() + " " + codigo + " - " + titulo;
    }
}
