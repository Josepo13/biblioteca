package biblioteca.modelo;

/** Error de regla de negocio. Las interfaces lo muestran como un mensaje claro (RNF-09). */
public class BibliotecaException extends RuntimeException {
    public BibliotecaException(String mensaje) {
        super(mensaje);
    }
}
