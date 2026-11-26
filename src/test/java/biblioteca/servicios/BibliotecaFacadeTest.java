package biblioteca.servicios;

import static org.junit.jupiter.api.Assertions.*;

import biblioteca.avisos.EventoDisponibilidad;
import biblioteca.modelo.BibliotecaException;
import biblioteca.modelo.Catalogo;
import biblioteca.modelo.CatalogoTestUtil;
import biblioteca.modelo.DatosRecurso;
import biblioteca.modelo.Prestamo;
import biblioteca.persistencia.Almacenamiento;
import biblioteca.persistencia.DatosBiblioteca;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Pruebas del flujo principal a través de la fachada (patrón Facade) con los demás patrones participando. */
class BibliotecaFacadeTest {
    private RelojSimulado reloj;
    private BibliotecaFacade b;

    @BeforeEach
    void preparar() {
        Catalogo catalogo = CatalogoTestUtil.limpio();
        reloj = new RelojSimulado(LocalDate.of(2026, 3, 2));
        Almacenamiento enMemoria = new Almacenamiento() {
            @Override public void guardar(DatosBiblioteca datos) { }
            @Override public DatosBiblioteca cargar() { return new DatosBiblioteca(); }
        };
        b = new BibliotecaFacade(catalogo, enMemoria, reloj);
        b.registrarRecurso("LIBRO", new DatosRecurso("L1", "Clean Code", "Martin", "Programación", "PH"));
        b.registrarRecurso("LIBRO", new DatosRecurso("L2", "Design Patterns", "Gamma", "Programación", "AW"));
        b.registrarRecurso("LIBRO", new DatosRecurso("L3", "Refactoring", "Fowler", "Programación", "AW"));
        b.registrarRecurso("LIBRO", new DatosRecurso("L4", "Cien años de soledad", "García Márquez", "Novela", "S"));
        b.registrarRecurso("EQUIPO", new DatosRecurso("E1", "Portátil", "Biblioteca", "Cómputo", "Lenovo"));
        b.registrarRecurso("REVISTA", new DatosRecurso("R1", "Revista de Ingeniería", "Varios", "Ing", "45"));
        b.registrarUsuario("U1", "Ana", "ESTUDIANTE");
        b.registrarUsuario("U2", "Luis", "DOCENTE");
        b.registrarUsuario("U3", "Marta", "EXTERNO");
        b.registrarUsuario("U4", "Carlos", "ESTUDIANTE");
    }

    private String mensaje(Runnable r) {
        return assertThrows(BibliotecaException.class, r::run).getMessage();
    }

    // ---- préstamo (RF-06, RF-07)
    @Test
    void prestaConElPlazoDelTipoDeRecurso() {
        Prestamo p = b.prestar("U1", "L1");
        assertEquals(LocalDate.of(2026, 3, 16), p.getVencimiento());
        assertFalse(b.recurso("L1").isDisponible());
    }

    @Test
    void elDocenteRecibeUnPlazoMasLargo() {
        assertEquals(LocalDate.of(2026, 3, 23), b.prestar("U2", "L1").getVencimiento());
    }

    @Test
    void noPrestaUnRecursoYaPrestado() {
        b.prestar("U1", "L1");
        assertTrue(mensaje(() -> b.prestar("U4", "L1")).contains("prestado"));
    }

    @Test
    void respetaElLimiteDePrestamosDelPerfil() {
        b.prestar("U1", "L1");
        b.prestar("U1", "L2");
        b.prestar("U1", "L3");
        assertTrue(mensaje(() -> b.prestar("U1", "L4")).contains("límite"));
    }

    @Test
    void elExternoNoPuedeLlevarEquipos() {
        assertTrue(mensaje(() -> b.prestar("U3", "E1")).contains("EXTERNO"));
        assertDoesNotThrow(() -> b.prestar("U3", "L1"));
    }

    @Test
    void rechazaUsuariosYRecursosQueNoExisten() {
        assertThrows(BibliotecaException.class, () -> b.prestar("NOEXISTE", "L1"));
        assertThrows(BibliotecaException.class, () -> b.prestar("U1", "NOEXISTE"));
    }

    // ---- devolución y multas (RF-09, RF-10, RF-11, RF-12)
    @Test
    void devolverATiempoNoGeneraMulta() {
        b.prestar("U1", "L1");
        reloj.avanzar(14);
        ResultadoDevolucion r = b.devolver("L1");
        assertFalse(r.hayMulta());
        assertTrue(b.recurso("L1").isDisponible());
    }

    @Test
    void devolverTardeGeneraMultaConLaPoliticaActiva() {
        b.prestar("U1", "L1");
        reloj.avanzar(14 + 5);
        ResultadoDevolucion r = b.devolver("L1");
        assertTrue(r.hayMulta());
        assertEquals(5, r.multa().getDiasRetraso());
        assertEquals(5000, r.multa().getMonto());
    }

    @Test
    void cambiarLaPoliticaEnEjecucionCambiaElCalculo() {
        b.prestar("U1", "L1");
        b.prestar("U4", "L2");
        reloj.avanzar(14 + 12);
        assertEquals(12000, b.devolver("L1").multa().getMonto());
        b.cambiarPoliticaMulta("TOPE");
        assertEquals(10000, b.devolver("L2").multa().getMonto());
        assertEquals("TOPE", b.politicaActiva().nombre());
    }

    @Test
    void conMultaPendienteNoSePrestaHastaPagarla() {
        b.prestar("U1", "L1");
        reloj.avanzar(20);
        b.devolver("L1");
        assertTrue(mensaje(() -> b.prestar("U1", "L2")).contains("multas pendientes"));
        b.pagarMulta(b.multasDe("U1").get(0).getId());
        assertDoesNotThrow(() -> b.prestar("U1", "L2"));
    }

    @Test
    void noSePuedePagarDosVecesLaMismaMulta() {
        b.prestar("U1", "L1");
        reloj.avanzar(20);
        b.devolver("L1");
        int id = b.multasDe("U1").get(0).getId();
        b.pagarMulta(id);
        assertThrows(BibliotecaException.class, () -> b.pagarMulta(id));
    }

    @Test
    void noSeDevuelveUnRecursoSinPrestamoVigente() {
        assertTrue(mensaje(() -> b.devolver("L1")).contains("no tiene un préstamo vigente"));
    }

    // ---- renovación (RF-08)
    @Test
    void renuevaHastaElMaximoDelTipo() {
        b.prestar("U1", "R1");
        Prestamo p = b.renovar("R1");
        assertEquals(LocalDate.of(2026, 3, 16), p.getVencimiento());
        assertTrue(mensaje(() -> b.renovar("R1")).contains("máximo"));
    }

    @Test
    void noRenuevaSiHayUsuariosEsperando() {
        b.prestar("U1", "L1");
        b.ponerEnEspera("U4", "L1");
        assertTrue(mensaje(() -> b.renovar("L1")).contains("esperando"));
    }

    @Test
    void noRenuevaUnPrestamoVencido() {
        b.prestar("U1", "L1");
        reloj.avanzar(15);
        assertTrue(mensaje(() -> b.renovar("L1")).contains("vencido"));
    }

    // ---- lista de espera y avisos (RF-13, RF-14, RF-15)
    @Test
    void alDevolverSeAvisaYSeReservaParaElPrimeroDeLaFila() {
        List<EventoDisponibilidad> avisos = new ArrayList<>();
        b.registrarAviso(avisos::add);
        b.prestar("U1", "L1");
        b.ponerEnEspera("U4", "L1");
        b.ponerEnEspera("U2", "L1");
        ResultadoDevolucion r = b.devolver("L1");
        assertEquals("U4", r.avisado().getId());
        assertEquals(1, avisos.size());
        assertEquals("U4", avisos.get(0).usuario().getId());
        assertEquals("U4", b.recurso("L1").getReservadoPara());
        assertEquals(List.of("U2"), b.esperaDe("L1").stream().map(u -> u.getId()).toList());
    }

    @Test
    void mientrasEstaReservadoSoloLoPuedeLlevarQuienEsperaba() {
        b.prestar("U1", "L1");
        b.ponerEnEspera("U4", "L1");
        b.devolver("L1");
        assertTrue(mensaje(() -> b.prestar("U2", "L1")).contains("reservado"));
        assertDoesNotThrow(() -> b.prestar("U4", "L1"));
        assertNull(b.recurso("L1").getReservadoPara());
    }

    @Test
    void siLaReservaVenceElRecursoPasaAlSiguienteDeLaFila() {
        List<EventoDisponibilidad> avisos = new ArrayList<>();
        b.registrarAviso(avisos::add);
        b.prestar("U1", "L1");
        b.ponerEnEspera("U4", "L1");
        b.ponerEnEspera("U2", "L1");
        b.devolver("L1");
        reloj.avanzar(ServicioPrestamos.DIAS_RESERVA + 1);
        assertTrue(mensaje(() -> b.prestar("U3", "L1")).contains("reservado"));
        assertEquals(2, avisos.size());
        assertEquals("U2", avisos.get(1).usuario().getId());
    }

    @Test
    void noSePuedeEsperarUnRecursoQueEstaDisponible() {
        assertTrue(mensaje(() -> b.ponerEnEspera("U1", "L1")).contains("disponible"));
    }

    @Test
    void quienTieneElRecursoNoPuedePonerseEnSuFila() {
        b.prestar("U1", "L1");
        assertTrue(mensaje(() -> b.ponerEnEspera("U1", "L1")).contains("ya tiene prestado"));
    }

    @Test
    void unUsuarioPuedeSalirDeLaFila() {
        b.prestar("U1", "L1");
        b.ponerEnEspera("U4", "L1");
        assertTrue(b.salirDeEspera("U4", "L1"));
        assertTrue(b.esperaDe("L1").isEmpty());
    }

    // ---- historial y reportes (RF-17, RF-18, RF-19)
    @Test
    void guardaElHistorialPorUsuarioYPorRecurso() {
        b.prestar("U1", "L1");
        b.devolver("L1");
        b.prestar("U4", "L1");
        assertEquals(1, b.historialDeUsuario("U1").size());
        assertEquals(2, b.historialDeRecurso("L1").size());
        assertEquals(1, b.prestamosVigentes().size());
    }

    @Test
    void reportaLosRecursosMasSolicitados() {
        b.prestar("U1", "L1"); b.devolver("L1");
        b.prestar("U4", "L1"); b.devolver("L1");
        b.prestar("U2", "L2");
        var filas = b.masSolicitados(5);
        assertEquals(2, filas.size());
        assertTrue(filas.get(0).clave().startsWith("L1"));
        assertEquals(2, filas.get(0).valor());
    }

    @Test
    void reportaPrestamosPorPerfilYMultasEnUnPeriodo() {
        b.prestar("U1", "L1");
        b.prestar("U2", "L2");
        reloj.avanzar(20);
        b.devolver("L1");
        b.devolver("L2");
        var perfiles = b.prestamosPorPerfil();
        assertEquals(1, perfiles.stream().filter(f -> f.clave().equals("ESTUDIANTE")).findFirst().get().valor());
        var multas = b.multasEnPeriodo(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));
        assertEquals(1, multas.cantidad());
        assertEquals(6000, multas.total());
        assertEquals(0, b.multasEnPeriodo(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31)).cantidad());
    }

    // ---- catálogo único (RF-02, RF-03)
    @Test
    void elCatalogoDeLaFachadaEsElSingleton() {
        assertSame(Catalogo.getInstance(), Catalogo.getInstance());
        b.registrarRecurso("LIBRO", new DatosRecurso("L9", "Nuevo", "", "", ""));
        assertNotNull(Catalogo.getInstance().obtener("L9"));
        assertEquals(1, b.buscarRecursos("nuevo").size());
    }

    @Test
    void noSePuedeCargarConElCatalogoLleno() {
        assertThrows(BibliotecaException.class, () -> b.cargar());
    }
}
