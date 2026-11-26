package biblioteca.modelo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Registro de perfiles por nombre. Un perfil nuevo (por ejemplo EGRESADO) se agrega con una línea. */
public final class RegistroPerfiles {
    private static final Map<String, PerfilUsuario> PERFILES = new LinkedHashMap<>();

    static {
        registrar(new PerfilEstudiante());
        registrar(new PerfilDocente());
        registrar(new PerfilExterno());
    }

    private RegistroPerfiles() {
    }

    public static synchronized void registrar(PerfilUsuario perfil) {
        PERFILES.put(perfil.nombre(), perfil);
    }

    public static synchronized PerfilUsuario de(String nombre) {
        PerfilUsuario p = nombre == null ? null : PERFILES.get(nombre.trim().toUpperCase(Locale.ROOT));
        if (p == null) {
            throw new BibliotecaException("Perfil de usuario desconocido: " + nombre);
        }
        return p;
    }

    public static synchronized List<String> nombres() {
        return new ArrayList<>(PERFILES.keySet());
    }
}
