package biblioteca.modelo;

public class EquipoFactory extends RecursoFactory {
    @Override protected Recurso crearRecurso(DatosRecurso datos) { return new Equipo(datos); }
    @Override public TipoRecurso tipo() { return TipoRecurso.EQUIPO; }
}
