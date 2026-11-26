package biblioteca.modelo;

public class Libro extends Recurso {
    public Libro(DatosRecurso datos) { super(datos); }
    @Override public TipoRecurso tipo() { return TipoRecurso.LIBRO; }
    @Override public int plazoPrestamoDias() { return 14; }
    @Override public int maxRenovaciones() { return 2; }
    @Override public String etiquetaDetalle() { return "Editorial"; }
}
