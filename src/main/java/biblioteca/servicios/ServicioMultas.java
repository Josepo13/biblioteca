package biblioteca.servicios;

import biblioteca.modelo.BibliotecaException;
import biblioteca.modelo.Multa;
import biblioteca.modelo.Usuario;
import biblioteca.politicas.MultaConTope;
import biblioteca.politicas.MultaFijaPorDia;
import biblioteca.politicas.MultaProgresiva;
import biblioteca.politicas.PoliticaMulta;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Context del patrón Strategy: guarda la política de multa activa y permite cambiarla en ejecución (RF-11). */
public class ServicioMultas {
    private final Map<String, PoliticaMulta> disponibles = new LinkedHashMap<>();
    private PoliticaMulta politica;
    private final List<Multa> multas = new ArrayList<>();
    private int siguienteId = 1;

    public ServicioMultas() {
        registrarPolitica(new MultaFijaPorDia());
        registrarPolitica(new MultaProgresiva());
        registrarPolitica(new MultaConTope());
        politica = disponibles.get("FIJA");
    }

    public final void registrarPolitica(PoliticaMulta p) { disponibles.put(p.nombre(), p); }

    public Map<String, PoliticaMulta> politicasDisponibles() { return new LinkedHashMap<>(disponibles); }

    public PoliticaMulta politicaActiva() { return politica; }

    public void cambiarPolitica(String nombre) {
        PoliticaMulta p = nombre == null ? null : disponibles.get(nombre.trim().toUpperCase(Locale.ROOT));
        if (p == null) throw new BibliotecaException("Política de multa desconocida: " + nombre);
        politica = p;
    }

    public int calcular(int diasRetraso) { return politica.calcular(diasRetraso); }

    public Multa registrar(Usuario usuario, String codigoRecurso, int diasRetraso, LocalDate fecha) {
        Multa m = new Multa(siguienteId++, usuario, codigoRecurso, diasRetraso, calcular(diasRetraso), fecha);
        multas.add(m);
        return m;
    }

    public List<Multa> deUsuario(String usuarioId) {
        List<Multa> r = new ArrayList<>();
        for (Multa m : multas) if (m.getUsuario().getId().equals(usuarioId)) r.add(m);
        return r;
    }

    public List<Multa> pendientesDe(String usuarioId) {
        List<Multa> r = new ArrayList<>();
        for (Multa m : deUsuario(usuarioId)) if (!m.isPagada()) r.add(m);
        return r;
    }

    public void pagar(int idMulta) {
        for (Multa m : multas) {
            if (m.getId() == idMulta) {
                if (m.isPagada()) throw new BibliotecaException("La multa " + idMulta + " ya está pagada");
                m.marcarPagada();
                return;
            }
        }
        throw new BibliotecaException("No existe la multa " + idMulta);
    }

    public List<Multa> todas() { return new ArrayList<>(multas); }

    void restaurar(List<Multa> cargadas) {
        multas.clear();
        multas.addAll(cargadas);
        siguienteId = cargadas.stream().mapToInt(Multa::getId).max().orElse(0) + 1;
    }
}
