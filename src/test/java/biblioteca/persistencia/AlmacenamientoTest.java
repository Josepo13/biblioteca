package biblioteca.persistencia;

import static org.junit.jupiter.api.Assertions.*;

import biblioteca.modelo.BibliotecaException;
import biblioteca.modelo.Catalogo;
import biblioteca.modelo.CatalogoTestUtil;
import biblioteca.modelo.DatosRecurso;
import biblioteca.servicios.BibliotecaFacade;
import biblioteca.servicios.RelojSimulado;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pruebas de persistencia (RF-20, RNF-10): lo guardado se recupera sin pérdida, en CSV y en JSON. */
class AlmacenamientoTest {
    @TempDir
    Path carpeta;

    private BibliotecaFacade nueva(Almacenamiento a) {
        Catalogo c = CatalogoTestUtil.limpio();
        return new BibliotecaFacade(c, a, new RelojSimulado(LocalDate.of(2026, 3, 2)));
    }

    private void comprobarIdaYVuelta(Function<Path, Almacenamiento> crear) {
        Almacenamiento almacenamiento = crear.apply(carpeta);
        BibliotecaFacade b = nueva(almacenamiento);
        b.registrarRecurso("LIBRO", new DatosRecurso("L1", "Redes, \"TCP/IP\" ilustrado", "Stevens", "Redes", "Addison, Wesley"));
        b.registrarRecurso("LIBRO", new DatosRecurso("L2", "Cien años de soledad", "García Márquez", "Novela", "Sudamericana"));
        b.registrarRecurso("EQUIPO", new DatosRecurso("E1", "Portátil", "Biblioteca", "Cómputo", "Lenovo"));
        b.registrarUsuario("U1", "Ana Ruiz", "ESTUDIANTE");
        b.registrarUsuario("U2", "Luis Pérez", "DOCENTE");
        b.registrarUsuario("U3", "Marta Gil", "EXTERNO");
        b.prestar("U1", "L1");
        b.prestar("U2", "L2");
        b.ponerEnEspera("U3", "L1");
        b.ponerEnEspera("U2", "L1");
        b.avanzarDias(20);
        b.devolver("L2");
        b.cambiarPoliticaMulta("PROGRESIVA");
        b.guardar();

        BibliotecaFacade r = nueva(crear.apply(carpeta));
        r.cargar();

        assertEquals(3, r.listarRecursos().size());
        assertEquals("Redes, \"TCP/IP\" ilustrado", r.recurso("L1").getTitulo());
        assertEquals("Addison, Wesley", r.recurso("L1").getDetalle());
        assertEquals("García Márquez", r.recurso("L2").getAutor());
        assertFalse(r.recurso("L1").isDisponible());
        assertTrue(r.recurso("L2").isDisponible());
        assertEquals(3, r.listarUsuarios().size());
        assertEquals("DOCENTE", r.usuario("U2").getPerfil().nombre());
        assertEquals(1, r.prestamosVigentes().size());
        assertEquals(1, r.historialDeRecurso("L1").size());
        assertTrue(r.historialDeRecurso("L1").get(0).isVigente());
        assertEquals(1, r.historialDeRecurso("L2").size());
        assertFalse(r.historialDeRecurso("L2").get(0).isVigente());
        assertEquals(List.of("U3", "U2"), r.esperaDe("L1").stream().map(u -> u.getId()).toList());
        assertEquals("PROGRESIVA", r.politicaActiva().nombre());
        assertEquals(LocalDate.of(2026, 3, 22), r.hoy());
        assertEquals(b.multasDe("U2").size(), r.multasDe("U2").size());
        // el estado cargado sigue funcionando: se puede devolver el préstamo vigente
        assertDoesNotThrow(() -> r.devolver("L1"));
    }

    @Test
    void csvGuardaYRecuperaTodoElEstado() {
        comprobarIdaYVuelta(AlmacenamientoCsv::new);
    }

    @Test
    void jsonGuardaYRecuperaTodoElEstado() {
        comprobarIdaYVuelta(p -> new AlmacenamientoJson(p.resolve("biblioteca.json")));
    }

    @Test
    void sinArchivosPreviosSeCargaUnEstadoVacio() {
        assertTrue(new AlmacenamientoCsv(carpeta.resolve("nueva")).cargar().recursos.isEmpty());
        assertTrue(new AlmacenamientoJson(carpeta.resolve("no-existe.json")).cargar().recursos.isEmpty());
    }

    @Test
    void unArchivoDanadoSeRechazaConUnMensajeClaro() throws Exception {
        Path json = carpeta.resolve("malo.json");
        Files.writeString(json, "{ esto no es json", StandardCharsets.UTF_8);
        assertThrows(BibliotecaException.class, () -> new AlmacenamientoJson(json).cargar());

        Path dir = carpeta.resolve("csvmalo");
        Files.createDirectories(dir);
        Files.writeString(dir.resolve("prestamos.csv"), "id,usuario,recurso,fechaPrestamo,vencimiento,renovaciones,fechaDevolucion\nxx,U1,L1,no-fecha,no-fecha,0,\n", StandardCharsets.UTF_8);
        assertThrows(BibliotecaException.class, () -> new AlmacenamientoCsv(dir).cargar());
    }

    @Test
    void elCsvEscapaComasYComillas() {
        assertEquals("\"a,b\"", AlmacenamientoCsv.escapar("a,b"));
        assertEquals("\"di \"\"hola\"\"\"", AlmacenamientoCsv.escapar("di \"hola\""));
        assertEquals(List.of("a,b", "di \"hola\"", "c"), AlmacenamientoCsv.partir("\"a,b\",\"di \"\"hola\"\"\",c"));
    }
}
