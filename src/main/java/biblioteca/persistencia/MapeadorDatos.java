package biblioteca.persistencia;

import biblioteca.modelo.BibliotecaException;
import biblioteca.modelo.DatosRecurso;
import biblioteca.modelo.Multa;
import biblioteca.modelo.Prestamo;
import biblioteca.modelo.RegistroFabricas;
import biblioteca.modelo.RegistroPerfiles;
import biblioteca.modelo.Recurso;
import biblioteca.modelo.TipoRecurso;
import biblioteca.modelo.Usuario;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Convierte el estado del sistema en tablas de texto (y de vuelta). Tanto el almacenamiento CSV
 * como el JSON trabajan sobre estas tablas, así que no repiten la lógica de conversión.
 * Al cargar, los recursos se crean con {@link RegistroFabricas} (Factory Method).
 */
public final class MapeadorDatos {
    public static final Map<String, List<String>> COLUMNAS = new LinkedHashMap<>();

    static {
        COLUMNAS.put("recursos", List.of("tipo", "codigo", "titulo", "autor", "categoria", "detalle", "disponible", "reservadoPara", "reservadoHasta"));
        COLUMNAS.put("usuarios", List.of("id", "nombre", "perfil"));
        COLUMNAS.put("prestamos", List.of("id", "usuario", "recurso", "fechaPrestamo", "vencimiento", "renovaciones", "fechaDevolucion"));
        COLUMNAS.put("multas", List.of("id", "usuario", "recurso", "dias", "monto", "fecha", "pagada"));
        COLUMNAS.put("esperas", List.of("recurso", "usuario", "orden"));
        COLUMNAS.put("config", List.of("clave", "valor"));
    }

    private MapeadorDatos() {
    }

    private static Map<String, String> fila(String... pares) {
        Map<String, String> f = new LinkedHashMap<>();
        for (int i = 0; i < pares.length; i += 2) f.put(pares[i], pares[i + 1] == null ? "" : pares[i + 1]);
        return f;
    }

    public static Map<String, List<Map<String, String>>> aTablas(DatosBiblioteca d) {
        Map<String, List<Map<String, String>>> t = new LinkedHashMap<>();
        for (String nombre : COLUMNAS.keySet()) t.put(nombre, new ArrayList<>());
        for (Recurso r : d.recursos) {
            t.get("recursos").add(fila("tipo", r.tipo().nombre(), "codigo", r.getCodigo(), "titulo", r.getTitulo(),
                    "autor", r.getAutor(), "categoria", r.getCategoria(), "detalle", r.getDetalle(),
                    "disponible", String.valueOf(r.isDisponible()), "reservadoPara", r.getReservadoPara(),
                    "reservadoHasta", r.getReservadoHasta() == null ? "" : r.getReservadoHasta().toString()));
        }
        for (Usuario u : d.usuarios) {
            t.get("usuarios").add(fila("id", u.getId(), "nombre", u.getNombre(), "perfil", u.getPerfil().nombre()));
        }
        for (Prestamo p : d.prestamos) {
            t.get("prestamos").add(fila("id", String.valueOf(p.getId()), "usuario", p.getUsuario().getId(),
                    "recurso", p.getRecurso().getCodigo(), "fechaPrestamo", p.getFechaPrestamo().toString(),
                    "vencimiento", p.getVencimiento().toString(), "renovaciones", String.valueOf(p.getRenovaciones()),
                    "fechaDevolucion", p.getFechaDevolucion() == null ? "" : p.getFechaDevolucion().toString()));
        }
        for (Multa m : d.multas) {
            t.get("multas").add(fila("id", String.valueOf(m.getId()), "usuario", m.getUsuario().getId(),
                    "recurso", m.getCodigoRecurso(), "dias", String.valueOf(m.getDiasRetraso()),
                    "monto", String.valueOf(m.getMonto()), "fecha", m.getFecha().toString(),
                    "pagada", String.valueOf(m.isPagada())));
        }
        for (Map.Entry<String, List<String>> e : d.esperas.entrySet()) {
            int orden = 1;
            for (String usuario : e.getValue()) {
                t.get("esperas").add(fila("recurso", e.getKey(), "usuario", usuario, "orden", String.valueOf(orden++)));
            }
        }
        if (d.politicaMulta != null) t.get("config").add(fila("clave", "politicaMulta", "valor", d.politicaMulta));
        if (d.fecha != null) t.get("config").add(fila("clave", "fecha", "valor", d.fecha.toString()));
        return t;
    }

    private static List<Map<String, String>> tabla(Map<String, List<Map<String, String>>> t, String nombre) {
        List<Map<String, String>> f = t.get(nombre);
        return f == null ? new ArrayList<>() : f;
    }

    private static String v(Map<String, String> fila, String col) {
        String s = fila.get(col);
        return s == null ? "" : s;
    }

    private static LocalDate fecha(String s) {
        return s == null || s.isBlank() ? null : LocalDate.parse(s.trim());
    }

    public static DatosBiblioteca desdeTablas(Map<String, List<Map<String, String>>> t) {
        try {
            DatosBiblioteca d = new DatosBiblioteca();
            Map<String, Recurso> recursos = new LinkedHashMap<>();
            for (Map<String, String> f : tabla(t, "recursos")) {
                Recurso r = RegistroFabricas.fabricaDe(TipoRecurso.de(v(f, "tipo")))
                        .crear(new DatosRecurso(v(f, "codigo"), v(f, "titulo"), v(f, "autor"), v(f, "categoria"), v(f, "detalle")));
                r.setDisponible(!"false".equalsIgnoreCase(v(f, "disponible")));
                String para = v(f, "reservadoPara");
                if (!para.isBlank()) r.reservar(para, fecha(v(f, "reservadoHasta")));
                recursos.put(r.getCodigo(), r);
                d.recursos.add(r);
            }
            Map<String, Usuario> usuarios = new LinkedHashMap<>();
            for (Map<String, String> f : tabla(t, "usuarios")) {
                Usuario u = new Usuario(v(f, "id"), v(f, "nombre"), RegistroPerfiles.de(v(f, "perfil")));
                usuarios.put(u.getId(), u);
                d.usuarios.add(u);
            }
            for (Map<String, String> f : tabla(t, "prestamos")) {
                Prestamo p = new Prestamo(Integer.parseInt(v(f, "id")), usuarios.get(v(f, "usuario")), recursos.get(v(f, "recurso")),
                        fecha(v(f, "fechaPrestamo")), fecha(v(f, "vencimiento")));
                p.restaurar(Integer.parseInt(v(f, "renovaciones")), fecha(v(f, "fechaDevolucion")));
                d.prestamos.add(p);
            }
            for (Map<String, String> f : tabla(t, "multas")) {
                Multa m = new Multa(Integer.parseInt(v(f, "id")), usuarios.get(v(f, "usuario")), v(f, "recurso"),
                        Integer.parseInt(v(f, "dias")), Integer.parseInt(v(f, "monto")), fecha(v(f, "fecha")));
                m.restaurarPagada("true".equalsIgnoreCase(v(f, "pagada")));
                d.multas.add(m);
            }
            List<Map<String, String>> esperas = new ArrayList<>(tabla(t, "esperas"));
            esperas.sort((a, b) -> Integer.compare(Integer.parseInt(v(a, "orden")), Integer.parseInt(v(b, "orden"))));
            for (Map<String, String> f : esperas) {
                d.esperas.computeIfAbsent(v(f, "recurso"), k -> new ArrayList<>()).add(v(f, "usuario"));
            }
            for (Map<String, String> f : tabla(t, "config")) {
                if ("politicaMulta".equals(v(f, "clave"))) d.politicaMulta = v(f, "valor");
                if ("fecha".equals(v(f, "clave"))) d.fecha = fecha(v(f, "valor"));
            }
            return d;
        } catch (BibliotecaException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new BibliotecaException("Los datos guardados están dañados: " + e.getMessage());
        }
    }
}
