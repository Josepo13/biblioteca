package biblioteca.modelo;

/**
 * Patrón Strategy, rol Strategy (aplicación 2). Cada perfil define límites y privilegios (RF-05).
 * {@link Usuario} es el Context y delega en su perfil.
 */
public interface PerfilUsuario {
    String nombre();

    int limitePrestamos();

    int plazoExtraDias();

    boolean permite(TipoRecurso tipo);
}
