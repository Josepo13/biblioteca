package biblioteca.servicios;

import biblioteca.modelo.Multa;
import biblioteca.modelo.Prestamo;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reportes de uso (RF-18, RF-19). */
public class ServicioReportes {
    public record Fila(String clave, long valor) { }

    public record ResumenMultas(int cantidad, long total) { }

    private final ServicioPrestamos prestamos;
    private final ServicioMultas multas;

    public ServicioReportes(ServicioPrestamos prestamos, ServicioMultas multas) {
        this.prestamos = prestamos;
        this.multas = multas;
    }

    /** Los {@code n} recursos con más préstamos, de mayor a menor. */
    public List<Fila> masSolicitados(int n) {
        Map<String, Long> conteo = new LinkedHashMap<>();
        for (Prestamo p : prestamos.todos()) {
            String clave = p.getRecurso().getCodigo() + " - " + p.getRecurso().getTitulo();
            conteo.merge(clave, 1L, Long::sum);
        }
        List<Fila> filas = new ArrayList<>();
        conteo.forEach((k, v) -> filas.add(new Fila(k, v)));
        filas.sort((a, b) -> Long.compare(b.valor(), a.valor()));
        return filas.size() > n ? new ArrayList<>(filas.subList(0, n)) : filas;
    }

    /** Número de préstamos por perfil de usuario. */
    public List<Fila> prestamosPorPerfil() {
        Map<String, Long> conteo = new LinkedHashMap<>();
        for (Prestamo p : prestamos.todos()) {
            conteo.merge(p.getUsuario().getPerfil().nombre(), 1L, Long::sum);
        }
        List<Fila> filas = new ArrayList<>();
        conteo.forEach((k, v) -> filas.add(new Fila(k, v)));
        return filas;
    }

    /** Cantidad y valor de las multas generadas entre dos fechas, ambas incluidas. */
    public ResumenMultas multasEnPeriodo(LocalDate desde, LocalDate hasta) {
        int cantidad = 0;
        long total = 0;
        for (Multa m : multas.todas()) {
            if (!m.getFecha().isBefore(desde) && !m.getFecha().isAfter(hasta)) {
                cantidad++;
                total += m.getMonto();
            }
        }
        return new ResumenMultas(cantidad, total);
    }
}
