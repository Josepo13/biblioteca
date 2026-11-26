package biblioteca.servicios;

import biblioteca.modelo.BibliotecaException;
import biblioteca.modelo.PerfilUsuario;
import biblioteca.modelo.RegistroPerfiles;
import biblioteca.modelo.Usuario;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ServicioUsuarios {
    private final Map<String, Usuario> usuarios = new LinkedHashMap<>();

    public Usuario registrar(String id, String nombre, String nombrePerfil) {
        PerfilUsuario perfil = RegistroPerfiles.de(nombrePerfil);
        Usuario u = new Usuario(id, nombre, perfil);
        if (usuarios.containsKey(u.getId())) {
            throw new BibliotecaException("Ya existe un usuario con el identificador " + u.getId());
        }
        usuarios.put(u.getId(), u);
        return u;
    }

    public Usuario obtener(String id) {
        Usuario u = id == null ? null : usuarios.get(id.trim());
        if (u == null) throw new BibliotecaException("No existe el usuario " + id);
        return u;
    }

    public void cambiarPerfil(String id, String nombrePerfil) {
        obtener(id).setPerfil(RegistroPerfiles.de(nombrePerfil));
    }

    public List<Usuario> todos() { return new ArrayList<>(usuarios.values()); }

    /** Restaura un usuario ya construido al cargar desde archivo. */
    void agregarExistente(Usuario u) { usuarios.put(u.getId(), u); }
}
