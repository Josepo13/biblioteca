package biblioteca.modelo;

public class Equipo extends Recurso {
    public Equipo(DatosRecurso datos) { super(datos); }
    @Override public TipoRecurso tipo() { return TipoRecurso.EQUIPO; }
    @Override public int plazoPrestamoDias() { return 3; }
    @Override public int maxRenovaciones() { return 1; }
    @Override public String etiquetaDetalle() { return "Marca"; }
}
