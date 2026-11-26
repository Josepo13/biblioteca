package biblioteca.modelo;

public class RevistaFactory extends RecursoFactory {
    @Override protected Recurso crearRecurso(DatosRecurso datos) { return new Revista(datos); }
    @Override public TipoRecurso tipo() { return TipoRecurso.REVISTA; }
}
