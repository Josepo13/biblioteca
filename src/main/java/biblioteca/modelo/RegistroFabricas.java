package biblioteca.modelo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Registro de fábricas por tipo. La consola, la interfaz gráfica y la carga de archivos piden
 * «un recurso de tipo X» aquí, sin condicionales. Un tipo nuevo se agrega con una línea de registro.
 */
public final class RegistroFabricas {
    private static final Map<TipoRecurso, RecursoFactory> FABRICAS = new LinkedHashMap<>();

    static {
        registrar(new LibroFactory());
        registrar(new RevistaFactory());
        registrar(new EquipoFactory());
    }

    private RegistroFabricas() {
    }

    public static synchronized void registrar(RecursoFactory fabrica) {
        FABRICAS.put(fabrica.tipo(), fabrica);
    }

    public static synchronized RecursoFactory fabricaDe(TipoRecurso tipo) {
        RecursoFactory f = FABRICAS.get(tipo);
        if (f == null) {
            throw new BibliotecaException("No hay fábrica registrada para el tipo " + tipo);
        }
        return f;
    }

    public static synchronized List<TipoRecurso> tipos() {
        return new ArrayList<>(FABRICAS.keySet());
    }
}
