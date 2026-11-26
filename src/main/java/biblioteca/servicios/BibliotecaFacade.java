package biblioteca.servicios;

import biblioteca.avisos.AvisoObserver;
import biblioteca.avisos.ListaEspera;
import biblioteca.modelo.BibliotecaException;
import biblioteca.modelo.Catalogo;
import biblioteca.modelo.DatosRecurso;
import biblioteca.modelo.Multa;
import biblioteca.modelo.Prestamo;
import biblioteca.modelo.RegistroFabricas;
import biblioteca.modelo.Recurso;
import biblioteca.modelo.TipoRecurso;
import biblioteca.modelo.Usuario;
import biblioteca.persistencia.Almacenamiento;
import biblioteca.persistencia.DatosBiblioteca;
import biblioteca.politicas.PoliticaMulta;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Patrón Facade. Es la única clase del núcleo que conocen la consola y la interfaz gráfica (RNF-01).
 * Coordina el catálogo, los servicios, la lista de espera y el almacenamiento, pero no contiene
 * reglas de negocio: solo delega.
 */
public class BibliotecaFacade {
    private final Catalogo catalogo;
    private final Almacenamiento almacenamiento;
    private final Reloj reloj;
    private final ListaEspera espera = new ListaEspera();
    private final ServicioUsuarios usuarios = new ServicioUsuarios();
    private final ServicioMultas multas = new ServicioMultas();
    private final ServicioPrestamos prestamos;
    private final ServicioReportes reportes;

    public BibliotecaFacade(Catalogo catalogo, Almacenamiento almacenamiento, Reloj reloj) {
        this.catalogo = catalogo;
        this.almacenamiento = almacenamiento;
        this.reloj = reloj;
        this.prestamos = new ServicioPrestamos(catalogo, espera, multas, reloj);
        this.reportes = new ServicioReportes(prestamos, multas);
    }

    // ---- catálogo (RF-01, RF-02, RF-03)
    public Recurso registrarRecurso(String tipo, DatosRecurso datos) {
        return RegistroFabricas.fabricaDe(TipoRecurso.de(tipo)).registrar(datos, catalogo);
    }
    public List<Recurso> buscarRecursos(String texto) { return catalogo.buscar(texto); }
    public List<Recurso> listarRecursos() { return catalogo.todos(); }
    public Recurso recurso(String codigo) { return catalogo.obtenerObligatorio(codigo); }
    public List<TipoRecurso> tiposDeRecurso() { return RegistroFabricas.tipos(); }

    // ---- usuarios (RF-04, RF-05)
    public Usuario registrarUsuario(String id, String nombre, String perfil) { return usuarios.registrar(id, nombre, perfil); }
    public void cambiarPerfil(String id, String perfil) { usuarios.cambiarPerfil(id, perfil); }
    public List<Usuario> listarUsuarios() { return usuarios.todos(); }
    public Usuario usuario(String id) { return usuarios.obtener(id); }

    // ---- préstamos (RF-07, RF-08, RF-09, RF-17)
    public Prestamo prestar(String usuarioId, String codigoRecurso) { return prestamos.prestar(usuarios.obtener(usuarioId), codigoRecurso); }
    public Prestamo renovar(String codigoRecurso) { return prestamos.renovar(codigoRecurso); }
    public ResultadoDevolucion devolver(String codigoRecurso) { return prestamos.devolver(codigoRecurso); }
    public List<Prestamo> prestamosVigentes() { return prestamos.vigentes(); }
    public List<Prestamo> historialDeUsuario(String usuarioId) { return prestamos.historialDeUsuario(usuarioId); }
    public List<Prestamo> historialDeRecurso(String codigo) { return prestamos.historialDeRecurso(codigo); }

    // ---- lista de espera y avisos (RF-13, RF-14, RF-15, RF-16)
    public void ponerEnEspera(String usuarioId, String codigoRecurso) { prestamos.ponerEnEspera(usuarios.obtener(usuarioId), codigoRecurso); }
    public boolean salirDeEspera(String usuarioId, String codigoRecurso) { return prestamos.salirDeEspera(usuarios.obtener(usuarioId), codigoRecurso); }
    public List<Usuario> esperaDe(String codigoRecurso) { return espera.enEspera(codigoRecurso); }
    public void registrarAviso(AvisoObserver observador) { espera.registrarObservador(observador); }
    public void quitarAviso(AvisoObserver observador) { espera.eliminarObservador(observador); }

    // ---- multas (RF-10, RF-11, RF-12)
    public List<Multa> multasDe(String usuarioId) { return multas.deUsuario(usuarioId); }
    public void pagarMulta(int idMulta) { multas.pagar(idMulta); }
    public Map<String, PoliticaMulta> politicasDeMulta() { return multas.politicasDisponibles(); }
    public PoliticaMulta politicaActiva() { return multas.politicaActiva(); }
    public void cambiarPoliticaMulta(String nombre) { multas.cambiarPolitica(nombre); }
    public void registrarPoliticaMulta(PoliticaMulta politica) { multas.registrarPolitica(politica); }

    // ---- reportes (RF-18, RF-19)
    public List<ServicioReportes.Fila> masSolicitados(int n) { return reportes.masSolicitados(n); }
    public List<ServicioReportes.Fila> prestamosPorPerfil() { return reportes.prestamosPorPerfil(); }
    public ServicioReportes.ResumenMultas multasEnPeriodo(LocalDate desde, LocalDate hasta) { return reportes.multasEnPeriodo(desde, hasta); }

    // ---- fecha de simulación
    public LocalDate hoy() { return reloj.hoy(); }
    public void avanzarDias(int dias) { reloj.avanzar(dias); }

    // ---- persistencia (RF-20)
    public void guardar() {
        DatosBiblioteca d = new DatosBiblioteca();
        d.recursos.addAll(catalogo.todos());
        d.usuarios.addAll(usuarios.todos());
        d.prestamos.addAll(prestamos.todos());
        d.multas.addAll(multas.todas());
        d.esperas.putAll(espera.instantanea());
        d.politicaMulta = multas.politicaActiva().nombre();
        d.fecha = reloj.hoy();
        almacenamiento.guardar(d);
    }

    /** Carga el estado guardado. Debe llamarse una sola vez, al iniciar, con el catálogo vacío. */
    public void cargar() {
        if (catalogo.tamano() > 0) {
            throw new BibliotecaException("Los datos solo pueden cargarse al iniciar, con el catálogo vacío");
        }
        DatosBiblioteca d = almacenamiento.cargar();
        d.recursos.forEach(catalogo::agregar);
        d.usuarios.forEach(usuarios::agregarExistente);
        prestamos.restaurar(d.prestamos);
        multas.restaurar(d.multas);
        for (Map.Entry<String, List<String>> e : d.esperas.entrySet()) {
            for (String id : e.getValue()) espera.agregar(e.getKey(), usuarios.obtener(id));
        }
        if (d.politicaMulta != null) multas.cambiarPolitica(d.politicaMulta);
        if (d.fecha != null) reloj.fijar(d.fecha);
    }
}
