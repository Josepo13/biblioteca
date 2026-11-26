package biblioteca.persistencia;

import biblioteca.modelo.BibliotecaException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Lector y escritor mínimo de JSON para tablas de texto (evita depender de una librería externa, RNF-06). */
final class MiniJson {
    private MiniJson() {
    }

    static String escribir(Map<String, List<Map<String, String>>> tablas) {
        StringBuilder sb = new StringBuilder("{\n");
        int t = 0;
        for (Map.Entry<String, List<Map<String, String>>> e : tablas.entrySet()) {
            sb.append("  \"").append(e.getKey()).append("\": [");
            int f = 0;
            for (Map<String, String> fila : e.getValue()) {
                sb.append(f++ == 0 ? "\n" : ",\n").append("    {");
                int c = 0;
                for (Map.Entry<String, String> celda : fila.entrySet()) {
                    sb.append(c++ == 0 ? "" : ", ").append(comillas(celda.getKey())).append(": ").append(comillas(celda.getValue()));
                }
                sb.append("}");
            }
            sb.append(f == 0 ? "]" : "\n  ]");
            sb.append(++t < tablas.size() ? ",\n" : "\n");
        }
        return sb.append("}\n").toString();
    }

    private static String comillas(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c)); else sb.append(c);
            }
        }
        return sb.append('"').toString();
    }

    @SuppressWarnings("unchecked")
    static Map<String, List<Map<String, String>>> leer(String json) {
        Object raiz = new Lector(json).valor();
        if (!(raiz instanceof Map)) throw new BibliotecaException("El archivo JSON no tiene el formato esperado");
        Map<String, List<Map<String, String>>> tablas = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : ((Map<String, Object>) raiz).entrySet()) {
            List<Map<String, String>> filas = new ArrayList<>();
            if (e.getValue() instanceof List) {
                for (Object o : (List<Object>) e.getValue()) {
                    Map<String, String> fila = new LinkedHashMap<>();
                    if (o instanceof Map) {
                        for (Map.Entry<String, Object> c : ((Map<String, Object>) o).entrySet()) {
                            fila.put(c.getKey(), c.getValue() == null ? "" : c.getValue().toString());
                        }
                    }
                    filas.add(fila);
                }
            }
            tablas.put(e.getKey(), filas);
        }
        return tablas;
    }

    private static final class Lector {
        private final String s;
        private int i;

        Lector(String s) { this.s = s; }

        private void espacios() { while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++; }

        private BibliotecaException error() { return new BibliotecaException("JSON inválido cerca de la posición " + i); }

        Object valor() {
            espacios();
            if (i >= s.length()) throw error();
            char c = s.charAt(i);
            if (c == '{') return objeto();
            if (c == '[') return lista();
            if (c == '"') return cadena();
            int ini = i;
            while (i < s.length() && ",]} \n\r\t".indexOf(s.charAt(i)) < 0) i++;
            String crudo = s.substring(ini, i);
            if (crudo.isEmpty()) throw error();
            return "null".equals(crudo) ? null : crudo;
        }

        private Map<String, Object> objeto() {
            Map<String, Object> m = new LinkedHashMap<>();
            i++;
            espacios();
            if (s.charAt(i) == '}') { i++; return m; }
            while (true) {
                espacios();
                String clave = cadena();
                espacios();
                if (s.charAt(i++) != ':') throw error();
                m.put(clave, valor());
                espacios();
                char c = s.charAt(i++);
                if (c == '}') return m;
                if (c != ',') throw error();
            }
        }

        private List<Object> lista() {
            List<Object> l = new ArrayList<>();
            i++;
            espacios();
            if (s.charAt(i) == ']') { i++; return l; }
            while (true) {
                l.add(valor());
                espacios();
                char c = s.charAt(i++);
                if (c == ']') return l;
                if (c != ',') throw error();
            }
        }

        private String cadena() {
            if (s.charAt(i) != '"') throw error();
            i++;
            StringBuilder sb = new StringBuilder();
            while (i < s.length()) {
                char c = s.charAt(i++);
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    char n = s.charAt(i++);
                    switch (n) {
                        case 'n': sb.append('\n'); break;
                        case 'r': sb.append('\r'); break;
                        case 't': sb.append('\t'); break;
                        case 'u': sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; break;
                        default: sb.append(n);
                    }
                } else sb.append(c);
            }
            throw error();
        }
    }
}
