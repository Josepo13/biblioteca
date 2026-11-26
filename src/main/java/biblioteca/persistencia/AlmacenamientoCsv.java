package biblioteca.persistencia;

import biblioteca.modelo.BibliotecaException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Guarda cada tabla en un archivo CSV dentro de una carpeta (RF-20). */
public class AlmacenamientoCsv implements Almacenamiento {
    private final Path carpeta;

    public AlmacenamientoCsv(Path carpeta) {
        this.carpeta = carpeta;
    }

    @Override
    public void guardar(DatosBiblioteca datos) {
        try {
            Files.createDirectories(carpeta);
            Map<String, List<Map<String, String>>> tablas = MapeadorDatos.aTablas(datos);
            for (Map.Entry<String, List<String>> e : MapeadorDatos.COLUMNAS.entrySet()) {
                StringBuilder sb = new StringBuilder(String.join(",", e.getValue())).append('\n');
                for (Map<String, String> fila : tablas.get(e.getKey())) {
                    List<String> celdas = new ArrayList<>();
                    for (String col : e.getValue()) celdas.add(escapar(fila.getOrDefault(col, "")));
                    sb.append(String.join(",", celdas)).append('\n');
                }
                Files.writeString(carpeta.resolve(e.getKey() + ".csv"), sb.toString(), StandardCharsets.UTF_8);
            }
        } catch (IOException ex) {
            throw new BibliotecaException("No se pudieron guardar los datos: " + ex.getMessage());
        }
    }

    @Override
    public DatosBiblioteca cargar() {
        try {
            Map<String, List<Map<String, String>>> tablas = new LinkedHashMap<>();
            for (String nombre : MapeadorDatos.COLUMNAS.keySet()) {
                Path archivo = carpeta.resolve(nombre + ".csv");
                List<Map<String, String>> filas = new ArrayList<>();
                if (Files.exists(archivo)) {
                    List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
                    if (!lineas.isEmpty()) {
                        List<String> cabecera = partir(lineas.get(0));
                        for (int i = 1; i < lineas.size(); i++) {
                            if (lineas.get(i).isBlank()) continue;
                            List<String> celdas = partir(lineas.get(i));
                            Map<String, String> fila = new LinkedHashMap<>();
                            for (int c = 0; c < cabecera.size(); c++) fila.put(cabecera.get(c), c < celdas.size() ? celdas.get(c) : "");
                            filas.add(fila);
                        }
                    }
                }
                tablas.put(nombre, filas);
            }
            return MapeadorDatos.desdeTablas(tablas);
        } catch (IOException ex) {
            throw new BibliotecaException("No se pudieron cargar los datos: " + ex.getMessage());
        }
    }

    static String escapar(String s) {
        String limpio = s.replace("\r", " ").replace("\n", " ");
        if (limpio.contains(",") || limpio.contains("\"")) {
            return "\"" + limpio.replace("\"", "\"\"") + "\"";
        }
        return limpio;
    }

    static List<String> partir(String linea) {
        List<String> celdas = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean entreComillas = false;
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (entreComillas) {
                if (c == '"') {
                    if (i + 1 < linea.length() && linea.charAt(i + 1) == '"') { actual.append('"'); i++; }
                    else entreComillas = false;
                } else actual.append(c);
            } else if (c == '"') entreComillas = true;
            else if (c == ',') { celdas.add(actual.toString()); actual.setLength(0); }
            else actual.append(c);
        }
        celdas.add(actual.toString());
        return celdas;
    }
}
