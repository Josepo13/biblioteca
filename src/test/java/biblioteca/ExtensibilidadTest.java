package biblioteca;

import static org.junit.jupiter.api.Assertions.*;

import biblioteca.avisos.AvisoObserver;
import biblioteca.modelo.CatalogoTestUtil;
import biblioteca.modelo.DatosRecurso;
import biblioteca.modelo.PerfilUsuario;
import biblioteca.modelo.RegistroFabricas;
import biblioteca.modelo.RegistroPerfiles;
import biblioteca.modelo.Recurso;
import biblioteca.modelo.RecursoFactory;
import biblioteca.modelo.TipoRecurso;
import biblioteca.persistencia.Almacenamiento;
import biblioteca.persistencia.DatosBiblioteca;
import biblioteca.politicas.PoliticaMulta;
import biblioteca.servicios.BibliotecaFacade;
import biblioteca.servicios.RelojSimulado;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Cambios de requisito (RNF-02): agregar un tipo de recurso, un perfil, una política de multa
 * y un medio de aviso se logra creando clases nuevas, sin modificar las que ya existen.
 */
class ExtensibilidadTest {

    static class Sala extends Recurso {
        Sala(DatosRecurso d) { super(d); }
        @Override public TipoRecurso tipo() { return TipoRecurso.de("SALA"); }
        @Override public int plazoPrestamoDias() { return 1; }
        @Override public int maxRenovaciones() { return 0; }
        @Override public String etiquetaDetalle() { return "Capacidad"; }
    }

    static class SalaFactory extends RecursoFactory {
        @Override protected Recurso crearRecurso(DatosRecurso d) { return new Sala(d); }
        @Override public TipoRecurso tipo() { return TipoRecurso.de("SALA"); }
    }

    static class PerfilEgresado implements PerfilUsuario {
        @Override public String nombre() { return "EGRESADO"; }
        @Override public int limitePrestamos() { return 2; }
        @Override public int plazoExtraDias() { return 3; }
        @Override public boolean permite(TipoRecurso tipo) { return !TipoRecurso.de("SALA").equals(tipo); }
    }

    static class MultaConGracia implements PoliticaMulta {
        @Override public String nombre() { return "GRACIA"; }
        @Override public int calcular(int dias) { return Math.max(0, dias - 2) * 1000; }
    }

    private BibliotecaFacade nueva() {
        Almacenamiento nulo = new Almacenamiento() {
            @Override public void guardar(DatosBiblioteca d) { }
            @Override public DatosBiblioteca cargar() { return new DatosBiblioteca(); }
        };
        return new BibliotecaFacade(CatalogoTestUtil.limpio(), nulo, new RelojSimulado(LocalDate.of(2026, 3, 2)));
    }

    @Test
    void unTipoNuevoDeRecursoSoloNecesitaSuClaseSuFabricaYUnRegistro() {
        RegistroFabricas.registrar(new SalaFactory());
        BibliotecaFacade b = nueva();
        Recurso sala = b.registrarRecurso("SALA", new DatosRecurso("S1", "Sala de estudio 1", "", "Estudio", "8 personas"));
        assertInstanceOf(Sala.class, sala);
        b.registrarUsuario("U1", "Ana", "ESTUDIANTE");
        assertEquals(LocalDate.of(2026, 3, 3), b.prestar("U1", "S1").getVencimiento());
    }

    @Test
    void unPerfilNuevoSePuedeUsarSinTocarUsuarioNiElServicio() {
        RegistroFabricas.registrar(new SalaFactory());
        RegistroPerfiles.registrar(new PerfilEgresado());
        BibliotecaFacade b = nueva();
        b.registrarRecurso("LIBRO", new DatosRecurso("L1", "A", "", "", ""));
        b.registrarRecurso("SALA", new DatosRecurso("S1", "Sala", "", "", ""));
        b.registrarUsuario("U1", "Pedro", "EGRESADO");
        assertEquals(LocalDate.of(2026, 3, 19), b.prestar("U1", "L1").getVencimiento());
        assertThrows(RuntimeException.class, () -> b.prestar("U1", "S1"));
    }

    @Test
    void unaPoliticaNuevaDeMultaSeActivaEnEjecucion() {
        BibliotecaFacade b = nueva();
        b.registrarPoliticaMulta(new MultaConGracia());
        b.registrarRecurso("LIBRO", new DatosRecurso("L1", "A", "", "", ""));
        b.registrarUsuario("U1", "Ana", "ESTUDIANTE");
        b.prestar("U1", "L1");
        b.avanzarDias(14 + 5);
        b.cambiarPoliticaMulta("GRACIA");
        assertEquals(3000, b.devolver("L1").multa().getMonto());
    }

    @Test
    void unMedioNuevoDeAvisoSoloNecesitaImplementarLaInterfaz() {
        BibliotecaFacade b = nueva();
        List<String> mensajes = new ArrayList<>();
        AvisoObserver telegram = e -> mensajes.add("Telegram a " + e.usuario().getNombre());
        b.registrarAviso(telegram);
        b.registrarRecurso("LIBRO", new DatosRecurso("L1", "A", "", "", ""));
        b.registrarUsuario("U1", "Ana", "ESTUDIANTE");
        b.registrarUsuario("U2", "Luis", "ESTUDIANTE");
        b.prestar("U1", "L1");
        b.ponerEnEspera("U2", "L1");
        b.devolver("L1");
        assertEquals(List.of("Telegram a Luis"), mensajes);
    }
}
