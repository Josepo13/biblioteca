package biblioteca.modelo;

import java.util.Locale;
import java.util.Objects;

/**
 * Tipo de recurso. Es un valor y no un enumerado para que agregar un tipo nuevo
 * (por ejemplo SALA) no obligue a modificar ninguna clase existente (RNF-02).
 */
public final class TipoRecurso {
    public static final TipoRecurso LIBRO = new TipoRecurso("LIBRO");
    public static final TipoRecurso REVISTA = new TipoRecurso("REVISTA");
    public static final TipoRecurso EQUIPO = new TipoRecurso("EQUIPO");

    private final String nombre;

    private TipoRecurso(String nombre) {
        this.nombre = nombre;
    }

    /** Devuelve el tipo con ese nombre; si no existe todavía, lo crea. */
    public static TipoRecurso de(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new BibliotecaException("El tipo de recurso es obligatorio");
        }
        String n = nombre.trim().toUpperCase(Locale.ROOT);
        switch (n) {
            case "LIBRO": return LIBRO;
            case "REVISTA": return REVISTA;
            case "EQUIPO": return EQUIPO;
            default: return new TipoRecurso(n);
        }
    }

    public String nombre() {
        return nombre;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof TipoRecurso && ((TipoRecurso) o).nombre.equals(nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
