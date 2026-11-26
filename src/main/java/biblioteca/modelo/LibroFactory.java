package biblioteca.modelo;

public class LibroFactory extends RecursoFactory {
    @Override protected Recurso crearRecurso(DatosRecurso datos) { return new Libro(datos); }
    @Override public TipoRecurso tipo() { return TipoRecurso.LIBRO; }
}
