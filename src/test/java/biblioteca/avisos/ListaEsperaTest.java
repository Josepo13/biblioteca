package biblioteca.avisos;

import static org.junit.jupiter.api.Assertions.*;

import biblioteca.modelo.BibliotecaException;
import biblioteca.modelo.DatosRecurso;
import biblioteca.modelo.Libro;
import biblioteca.modelo.PerfilEstudiante;
import biblioteca.modelo.Recurso;
import biblioteca.modelo.Usuario;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Pruebas del patrón Observer (RF-13, RF-14, RF-15, RF-16). */
class ListaEsperaTest {
    private ListaEspera espera;
    private Recurso recurso;
    private Usuario ana;
    private Usuario luis;

    @BeforeEach
    void preparar() {
        espera = new ListaEspera();
        recurso = new Libro(new DatosRecurso("L1", "Clean Code", "Martin", "Prog", "PH"));
        ana = new Usuario("U1", "Ana", new PerfilEstudiante());
        luis = new Usuario("U2", "Luis", new PerfilEstudiante());
    }

    private EventoDisponibilidad evento() {
        return new EventoDisponibilidad(recurso, ana, LocalDate.of(2026, 3, 2), LocalDate.of(2026, 3, 4));
    }

    @Test
    void todosLosObservadoresRecibenElAviso() {
        List<EventoDisponibilidad> a = new ArrayList<>();
        List<EventoDisponibilidad> b = new ArrayList<>();
        espera.registrarObservador(a::add);
        espera.registrarObservador(b::add);
        espera.notificar(evento());
        assertEquals(1, a.size());
        assertEquals(1, b.size());
        assertSame(recurso, a.get(0).recurso());
    }

    @Test
    void unObservadorDadoDeBajaYaNoRecibeAvisos() {
        List<EventoDisponibilidad> recibidos = new ArrayList<>();
        AvisoObserver o = recibidos::add;
        espera.registrarObservador(o);
        espera.eliminarObservador(o);
        espera.notificar(evento());
        assertTrue(recibidos.isEmpty());
        assertEquals(0, espera.cantidadObservadores());
    }

    @Test
    void siUnObservadorFallaLosDemasIgualReciben() {
        List<EventoDisponibilidad> recibidos = new ArrayList<>();
        espera.registrarObservador(e -> { throw new IllegalStateException("falla"); });
        espera.registrarObservador(recibidos::add);
        assertDoesNotThrow(() -> espera.notificar(evento()));
        assertEquals(1, recibidos.size());
        assertEquals(1, espera.errores().size());
    }

    @Test
    void laFilaEsPrimeroEnLlegarPrimeroEnSalir() {
        espera.agregar("L1", ana);
        espera.agregar("L1", luis);
        assertEquals(List.of(ana, luis), espera.enEspera("L1"));
        assertSame(ana, espera.siguiente("L1"));
        assertSame(luis, espera.siguiente("L1"));
        assertNull(espera.siguiente("L1"));
    }

    @Test
    void noSePuedeEstarDosVecesEnLaMismaFila() {
        espera.agregar("L1", ana);
        assertThrows(BibliotecaException.class, () -> espera.agregar("L1", ana));
    }

    @Test
    void unUsuarioPuedeSalirDeLaFila() {
        espera.agregar("L1", ana);
        assertTrue(espera.quitar("L1", ana));
        assertFalse(espera.quitar("L1", ana));
        assertFalse(espera.hayEsperando("L1"));
    }

    @Test
    void elCorreoSimuladoGuardaElMensajeEnLaBandeja() {
        AvisoCorreoSimulado correo = new AvisoCorreoSimulado();
        correo.actualizar(evento());
        assertEquals(1, correo.bandeja().size());
        assertTrue(correo.bandeja().get(0).contains("Clean Code"));
    }

    @Test
    void elAvisoDeArchivoEscribeUnaLineaPorAviso(@org.junit.jupiter.api.io.TempDir java.nio.file.Path carpeta) throws Exception {
        java.nio.file.Path log = carpeta.resolve("avisos.log");
        AvisoArchivo aviso = new AvisoArchivo(log);
        aviso.actualizar(evento());
        aviso.actualizar(evento());
        assertEquals(2, java.nio.file.Files.readAllLines(log).size());
    }
}
