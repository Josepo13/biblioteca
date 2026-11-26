package biblioteca.persistencia;

import biblioteca.modelo.Multa;
import biblioteca.modelo.Prestamo;
import biblioteca.modelo.Recurso;
import biblioteca.modelo.Usuario;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Foto completa del estado del sistema, lo que se guarda y se carga (RF-20). */
public class DatosBiblioteca {
    public final List<Recurso> recursos = new ArrayList<>();
    public final List<Usuario> usuarios = new ArrayList<>();
    public final List<Prestamo> prestamos = new ArrayList<>();
    public final List<Multa> multas = new ArrayList<>();
    /** Código de recurso a ids de usuario, en orden de llegada. */
    public final Map<String, List<String>> esperas = new LinkedHashMap<>();
    public String politicaMulta;
    public LocalDate fecha;
}
