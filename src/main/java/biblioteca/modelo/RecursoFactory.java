package biblioteca.modelo;

/**
 * Patrón Factory Method, rol Creator.
 * {@link #crearRecurso} es el método fábrica que redefinen las subclases;
 * {@link #registrar} es la operación del Creator que usa el producto sin saber de qué tipo es.
 */
public abstract class RecursoFactory {

    /** Método fábrica: cada subclase decide qué clase concreta instanciar. */
    protected abstract Recurso crearRecurso(DatosRecurso datos);

    /** Tipo de recurso que crea esta fábrica. */
    public abstract TipoRecurso tipo();

    /** Crea el recurso sin agregarlo al catálogo (la carga desde archivo usa este método). */
    public final Recurso crear(DatosRecurso datos) {
        validar(datos);
        return crearRecurso(datos);
    }

    /** Crea el recurso y lo agrega al catálogo (RF-01). */
    public final Recurso registrar(DatosRecurso datos, Catalogo catalogo) {
        Recurso recurso = crear(datos);
        catalogo.agregar(recurso);
        return recurso;
    }

    private void validar(DatosRecurso datos) {
        if (datos == null || datos.codigo() == null || datos.codigo().isBlank()) {
            throw new BibliotecaException("El código del recurso es obligatorio");
        }
        if (datos.titulo() == null || datos.titulo().isBlank()) {
            throw new BibliotecaException("El título del recurso es obligatorio");
        }
    }
}
