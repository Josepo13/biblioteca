package biblioteca.persistencia;

/**
 * Interfaz de almacenamiento. El núcleo depende de ella y no del formato de archivo,
 * así que cambiar de CSV a JSON no toca el resto del sistema.
 */
public interface Almacenamiento {
    void guardar(DatosBiblioteca datos);

    /** Carga los datos guardados; si no hay nada guardado devuelve un conjunto vacío. */
    DatosBiblioteca cargar();
}
