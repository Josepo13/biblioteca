package biblioteca.modelo;

/** Context del patrón Strategy: delega los límites y privilegios en su {@link PerfilUsuario}. */
public class Usuario {
    private final String id;
    private final String nombre;
    private PerfilUsuario perfil;

    public Usuario(String id, String nombre, PerfilUsuario perfil) {
        if (id == null || id.isBlank()) throw new BibliotecaException("El identificador del usuario es obligatorio");
        if (nombre == null || nombre.isBlank()) throw new BibliotecaException("El nombre del usuario es obligatorio");
        this.id = id.trim();
        this.nombre = nombre.trim();
        this.perfil = perfil;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public PerfilUsuario getPerfil() { return perfil; }
    public void setPerfil(PerfilUsuario perfil) { this.perfil = perfil; }

    public int limitePrestamos() { return perfil.limitePrestamos(); }
    public int plazoExtraDias() { return perfil.plazoExtraDias(); }
    public boolean puedeLlevar(TipoRecurso tipo) { return perfil.permite(tipo); }

    @Override
    public String toString() {
        return id + " - " + nombre + " (" + perfil.nombre() + ")";
    }
}
