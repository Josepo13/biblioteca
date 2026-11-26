package biblioteca.consola;

import biblioteca.modelo.BibliotecaException;
import biblioteca.modelo.DatosRecurso;
import biblioteca.modelo.Multa;
import biblioteca.modelo.Prestamo;
import biblioteca.modelo.RegistroPerfiles;
import biblioteca.modelo.Recurso;
import biblioteca.modelo.TipoRecurso;
import biblioteca.modelo.Usuario;
import biblioteca.servicios.BibliotecaFacade;
import biblioteca.servicios.ResultadoDevolucion;
import biblioteca.servicios.ServicioReportes;
import java.io.InputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/** Interfaz de consola (RF-21). Solo conoce {@link BibliotecaFacade}. */
public class ConsolaApp {
    private final BibliotecaFacade biblioteca;
    private final Scanner entrada;
    private final PrintStream salida;

    public ConsolaApp(BibliotecaFacade biblioteca, InputStream entrada, PrintStream salida) {
        this.biblioteca = biblioteca;
        this.entrada = new Scanner(entrada, "UTF-8");
        this.salida = salida;
        this.biblioteca.registrarAviso(new AvisoConsola(salida));
    }

    public void ejecutar() {
        boolean seguir = true;
        while (seguir) {
            menu();
            String op = leer("Opción");
            if (op == null) { guardarYSalir(); return; }
            try {
                switch (op.trim()) {
                    case "1": menuCatalogo(); break;
                    case "2": menuUsuarios(); break;
                    case "3": prestar(); break;
                    case "4": renovar(); break;
                    case "5": devolver(); break;
                    case "6": menuEspera(); break;
                    case "7": menuMultas(); break;
                    case "8": menuReportes(); break;
                    case "9": historial(); break;
                    case "10": avanzarFecha(); break;
                    case "11": prestamosVigentes(); break;
                    case "0": seguir = false; break;
                    default: salida.println("Opción no válida.");
                }
            } catch (BibliotecaException e) {
                salida.println("  ** " + e.getMessage());
            } catch (RuntimeException e) {
                salida.println("  ** Error inesperado: " + e.getMessage());
            }
        }
        guardarYSalir();
    }

    private void guardarYSalir() {
        try {
            biblioteca.guardar();
            salida.println("Datos guardados. Hasta pronto.");
        } catch (BibliotecaException e) {
            salida.println("  ** " + e.getMessage());
        }
    }

    private void menu() {
        salida.println();
        salida.println("===== BIBLIOTECA · Fecha del sistema: " + biblioteca.hoy() + " =====");
        salida.println(" 1. Catálogo           2. Usuarios            3. Prestar");
        salida.println(" 4. Renovar            5. Devolver            6. Lista de espera");
        salida.println(" 7. Multas             8. Reportes            9. Historial");
        salida.println("10. Avanzar fecha     11. Préstamos vigentes  0. Guardar y salir");
    }

    private String leer(String pregunta) {
        salida.print(pregunta + ": ");
        salida.flush();
        return entrada.hasNextLine() ? entrada.nextLine().trim() : null;
    }

    private String pedir(String pregunta) {
        String s = leer(pregunta);
        if (s == null) throw new BibliotecaException("Entrada terminada");
        return s;
    }

    private int pedirEntero(String pregunta) {
        String s = pedir(pregunta);
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new BibliotecaException("«" + s + "» no es un número válido");
        }
    }

    private void menuCatalogo() {
        salida.println("-- Catálogo: a) agregar  b) listar  c) buscar");
        switch (pedir("Opción").toLowerCase()) {
            case "a": {
                salida.println("Tipos disponibles: " + biblioteca.tiposDeRecurso());
                String tipo = pedir("Tipo");
                String codigo = pedir("Código");
                String titulo = pedir("Título o nombre");
                String autor = pedir("Autor (o responsable)");
                String categoria = pedir("Categoría");
                String detalle = pedir("Editorial, edición o marca");
                Recurso r = biblioteca.registrarRecurso(tipo, new DatosRecurso(codigo, titulo, autor, categoria, detalle));
                salida.println("Registrado: " + r);
                break;
            }
            case "b": mostrarRecursos(biblioteca.listarRecursos()); break;
            case "c": mostrarRecursos(biblioteca.buscarRecursos(pedir("Texto a buscar"))); break;
            default: salida.println("Opción no válida.");
        }
    }

    private void mostrarRecursos(List<Recurso> recursos) {
        if (recursos.isEmpty()) { salida.println("No hay recursos."); return; }
        for (Recurso r : recursos) {
            String estado = !r.isDisponible() ? "PRESTADO"
                    : r.getReservadoPara() != null ? "RESERVADO (" + r.getReservadoPara() + " hasta " + r.getReservadoHasta() + ")"
                    : "DISPONIBLE";
            salida.printf("  %-8s %-8s %-34s %-18s %-12s %s%n", r.getCodigo(), r.tipo(), r.getTitulo(), r.getAutor(), r.getCategoria(), estado);
        }
    }

    private void menuUsuarios() {
        salida.println("-- Usuarios: a) registrar  b) listar  c) cambiar perfil");
        switch (pedir("Opción").toLowerCase()) {
            case "a": {
                salida.println("Perfiles: " + RegistroPerfiles.nombres());
                Usuario u = biblioteca.registrarUsuario(pedir("Identificador"), pedir("Nombre"), pedir("Perfil"));
                salida.println("Registrado: " + u);
                break;
            }
            case "b":
                if (biblioteca.listarUsuarios().isEmpty()) salida.println("No hay usuarios.");
                biblioteca.listarUsuarios().forEach(u -> salida.println("  " + u));
                break;
            case "c":
                biblioteca.cambiarPerfil(pedir("Identificador"), pedir("Perfil nuevo"));
                salida.println("Perfil actualizado.");
                break;
            default: salida.println("Opción no válida.");
        }
    }

    private void prestar() {
        Prestamo p = biblioteca.prestar(pedir("Identificador del usuario"), pedir("Código del recurso"));
        salida.println("Préstamo registrado. Vence el " + p.getVencimiento() + ".");
    }

    private void renovar() {
        Prestamo p = biblioteca.renovar(pedir("Código del recurso"));
        salida.println("Renovado. Nuevo vencimiento: " + p.getVencimiento() + " (renovaciones: " + p.getRenovaciones() + ").");
    }

    private void devolver() {
        ResultadoDevolucion r = biblioteca.devolver(pedir("Código del recurso"));
        salida.println("Devuelto.");
        if (r.hayMulta()) salida.println("  Multa generada: $" + r.multa().getMonto() + " por " + r.multa().getDiasRetraso() + " día(s) de retraso (política " + biblioteca.politicaActiva().nombre() + ").");
        if (r.huboAviso()) salida.println("  Se avisó a " + r.avisado().getNombre() + ", primero de la lista de espera.");
    }

    private void menuEspera() {
        salida.println("-- Lista de espera: a) ponerse en fila  b) salir de la fila  c) ver fila");
        switch (pedir("Opción").toLowerCase()) {
            case "a":
                biblioteca.ponerEnEspera(pedir("Identificador del usuario"), pedir("Código del recurso"));
                salida.println("Usuario agregado a la lista de espera.");
                break;
            case "b":
                salida.println(biblioteca.salirDeEspera(pedir("Identificador del usuario"), pedir("Código del recurso"))
                        ? "Usuario retirado de la fila." : "El usuario no estaba en la fila.");
                break;
            case "c": {
                List<Usuario> fila = biblioteca.esperaDe(pedir("Código del recurso"));
                if (fila.isEmpty()) salida.println("Nadie está esperando.");
                int n = 1;
                for (Usuario u : fila) salida.println("  " + n++ + ". " + u);
                break;
            }
            default: salida.println("Opción no válida.");
        }
    }

    private void menuMultas() {
        salida.println("-- Multas: a) consultar de un usuario  b) pagar  c) cambiar política   (activa: " + biblioteca.politicaActiva().nombre() + ")");
        switch (pedir("Opción").toLowerCase()) {
            case "a": {
                List<Multa> ms = biblioteca.multasDe(pedir("Identificador del usuario"));
                if (ms.isEmpty()) salida.println("Sin multas.");
                for (Multa m : ms) salida.println("  #" + m.getId() + " recurso " + m.getCodigoRecurso() + " · " + m.getDiasRetraso() + " día(s) · $" + m.getMonto() + " · " + (m.isPagada() ? "PAGADA" : "PENDIENTE"));
                break;
            }
            case "b":
                biblioteca.pagarMulta(pedirEntero("Número de la multa"));
                salida.println("Multa marcada como pagada.");
                break;
            case "c":
                salida.println("Políticas: " + biblioteca.politicasDeMulta().keySet());
                biblioteca.cambiarPoliticaMulta(pedir("Política"));
                salida.println("Política activa: " + biblioteca.politicaActiva().nombre());
                break;
            default: salida.println("Opción no válida.");
        }
    }

    private void menuReportes() {
        salida.println("-- Reportes: a) más solicitados  b) préstamos por perfil  c) multas en un periodo");
        switch (pedir("Opción").toLowerCase()) {
            case "a": mostrarFilas(biblioteca.masSolicitados(5)); break;
            case "b": mostrarFilas(biblioteca.prestamosPorPerfil()); break;
            case "c": {
                LocalDate desde = fecha(pedir("Desde (AAAA-MM-DD)"));
                LocalDate hasta = fecha(pedir("Hasta (AAAA-MM-DD)"));
                ServicioReportes.ResumenMultas r = biblioteca.multasEnPeriodo(desde, hasta);
                salida.println("  " + r.cantidad() + " multa(s) por un total de $" + r.total());
                break;
            }
            default: salida.println("Opción no válida.");
        }
    }

    private LocalDate fecha(String s) {
        try {
            return LocalDate.parse(s);
        } catch (RuntimeException e) {
            throw new BibliotecaException("Fecha inválida: " + s + " (use AAAA-MM-DD)");
        }
    }

    private void mostrarFilas(List<ServicioReportes.Fila> filas) {
        if (filas.isEmpty()) salida.println("Todavía no hay préstamos.");
        for (ServicioReportes.Fila f : filas) salida.println("  " + f.valor() + " · " + f.clave());
    }

    private void historial() {
        salida.println("-- Historial: a) de un usuario  b) de un recurso");
        List<Prestamo> ps;
        switch (pedir("Opción").toLowerCase()) {
            case "a": ps = biblioteca.historialDeUsuario(pedir("Identificador del usuario")); break;
            case "b": ps = biblioteca.historialDeRecurso(pedir("Código del recurso")); break;
            default: salida.println("Opción no válida."); return;
        }
        if (ps.isEmpty()) salida.println("Sin préstamos.");
        for (Prestamo p : ps) mostrarPrestamo(p);
    }

    private void prestamosVigentes() {
        List<Prestamo> ps = biblioteca.prestamosVigentes();
        if (ps.isEmpty()) salida.println("No hay préstamos vigentes.");
        for (Prestamo p : ps) mostrarPrestamo(p);
    }

    private void mostrarPrestamo(Prestamo p) {
        salida.println("  #" + p.getId() + " " + p.getUsuario().getId() + " ← " + p.getRecurso().getCodigo() + " «" + p.getRecurso().getTitulo()
                + "» · desde " + p.getFechaPrestamo() + " · vence " + p.getVencimiento()
                + (p.isVigente() ? " · VIGENTE" : " · devuelto " + p.getFechaDevolucion()));
    }

    private void avanzarFecha() {
        biblioteca.avanzarDias(pedirEntero("Días a avanzar"));
        salida.println("Nueva fecha del sistema: " + biblioteca.hoy());
    }
}
