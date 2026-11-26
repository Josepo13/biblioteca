package biblioteca.modelo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Patrón Singleton. Hay un único catálogo mientras el programa se ejecuta (RF-03, RNF-03),
 * así que la consola y la interfaz gráfica siempre ven el mismo estado.
 * Se usa la inicialización perezosa con clase interna (segura entre hilos).
 */
public final class Catalogo {

    private static final class Holder {
        private static final Catalogo INSTANCIA = new Catalogo();
    }

    private final Map<String, Recurso> recursos = new LinkedHashMap<>();

    private Catalogo() {
    }

    public static Catalogo getInstance() {
        return Holder.INSTANCIA;
    }

    public synchronized void agregar(Recurso recurso) {
        if (recursos.containsKey(recurso.getCodigo())) {
            throw new BibliotecaException("Ya existe un recurso con el código " + recurso.getCodigo());
        }
        recursos.put(recurso.getCodigo(), recurso);
    }

    /** Devuelve el recurso o null si no existe. */
    public synchronized Recurso obtener(String codigo) {
        return codigo == null ? null : recursos.get(codigo.trim());
    }

    public synchronized Recurso obtenerObligatorio(String codigo) {
        Recurso r = obtener(codigo);
        if (r == null) {
            throw new BibliotecaException("No existe el recurso con código " + codigo);
        }
        return r;
    }

    public synchronized List<Recurso> todos() {
        return new ArrayList<>(recursos.values());
    }

    /** Busca por título, autor o categoría, sin distinguir mayúsculas (RF-02). */
    public synchronized List<Recurso> buscar(String texto) {
        List<Recurso> resultado = new ArrayList<>();
        if (texto == null || texto.isBlank()) {
            return todos();
        }
        String t = texto.trim().toLowerCase(Locale.ROOT);
        for (Recurso r : recursos.values()) {
            if (r.getTitulo().toLowerCase(Locale.ROOT).contains(t)
                    || r.getAutor().toLowerCase(Locale.ROOT).contains(t)
                    || r.getCategoria().toLowerCase(Locale.ROOT).contains(t)) {
                resultado.add(r);
            }
        }
        return resultado;
    }

    public synchronized int tamano() {
        return recursos.size();
    }

    /** Solo para pruebas: vacía el catálogo. Visibilidad de paquete a propósito. */
    synchronized void reiniciar() {
        recursos.clear();
    }
}
