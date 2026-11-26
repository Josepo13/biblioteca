package biblioteca.avisos;

import biblioteca.modelo.BibliotecaException;
import biblioteca.modelo.Usuario;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Patrón Observer, rol Subject. Guarda las filas de espera por recurso (RF-13, RF-15) y mantiene
 * los observadores que reciben el aviso cuando el recurso se libera (RF-14).
 */
public class ListaEspera {
    private final Map<String, Deque<Usuario>> filas = new LinkedHashMap<>();
    private final List<AvisoObserver> observadores = new ArrayList<>();
    private final List<String> errores = new ArrayList<>();

    public void registrarObservador(AvisoObserver observador) {
        if (!observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public void eliminarObservador(AvisoObserver observador) {
        observadores.remove(observador);
    }

    public int cantidadObservadores() {
        return observadores.size();
    }

    /** Avisa a todos los observadores. Si uno falla, los demás igual reciben el aviso. */
    public void notificar(EventoDisponibilidad evento) {
        for (AvisoObserver o : new ArrayList<>(observadores)) {
            try {
                o.actualizar(evento);
            } catch (RuntimeException e) {
                errores.add(o.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
    }

    /** Errores ocurridos al notificar, para diagnóstico. */
    public List<String> errores() {
        return new ArrayList<>(errores);
    }

    public void agregar(String codigoRecurso, Usuario usuario) {
        Deque<Usuario> fila = filas.computeIfAbsent(codigoRecurso, k -> new ArrayDeque<>());
        if (fila.stream().anyMatch(u -> u.getId().equals(usuario.getId()))) {
            throw new BibliotecaException("El usuario " + usuario.getId() + " ya está en la lista de espera de " + codigoRecurso);
        }
        fila.addLast(usuario);
    }

    public boolean quitar(String codigoRecurso, Usuario usuario) {
        Deque<Usuario> fila = filas.get(codigoRecurso);
        return fila != null && fila.removeIf(u -> u.getId().equals(usuario.getId()));
    }

    public boolean hayEsperando(String codigoRecurso) {
        Deque<Usuario> fila = filas.get(codigoRecurso);
        return fila != null && !fila.isEmpty();
    }

    /** Saca de la fila al primer usuario, o devuelve null si no hay nadie. */
    public Usuario siguiente(String codigoRecurso) {
        Deque<Usuario> fila = filas.get(codigoRecurso);
        return fila == null ? null : fila.pollFirst();
    }

    public List<Usuario> enEspera(String codigoRecurso) {
        Deque<Usuario> fila = filas.get(codigoRecurso);
        return fila == null ? new ArrayList<>() : new ArrayList<>(fila);
    }

    /** Códigos de recurso con fila y los ids de sus usuarios, en orden (para guardar en archivo). */
    public Map<String, List<String>> instantanea() {
        Map<String, List<String>> r = new LinkedHashMap<>();
        for (Map.Entry<String, Deque<Usuario>> e : filas.entrySet()) {
            List<String> ids = new ArrayList<>();
            for (Usuario u : e.getValue()) ids.add(u.getId());
            if (!ids.isEmpty()) r.put(e.getKey(), ids);
        }
        return r;
    }
}
