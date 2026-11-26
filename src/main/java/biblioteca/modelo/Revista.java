package biblioteca.modelo;

public class Revista extends Recurso {
    public Revista(DatosRecurso datos) { super(datos); }
    @Override public TipoRecurso tipo() { return TipoRecurso.REVISTA; }
    @Override public int plazoPrestamoDias() { return 7; }
    @Override public int maxRenovaciones() { return 1; }
    @Override public String etiquetaDetalle() { return "Edición"; }
}
