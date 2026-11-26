package biblioteca.consola;

import static org.junit.jupiter.api.Assertions.*;

import biblioteca.DatosDemo;
import biblioteca.modelo.CatalogoTestUtil;
import biblioteca.persistencia.AlmacenamientoCsv;
import biblioteca.servicios.BibliotecaFacade;
import biblioteca.servicios.RelojSimulado;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pruebas de la interfaz de consola (RF-21, RNF-08, RNF-09): menús, mensajes claros y sin cerrarse ante errores. */
class ConsolaAppTest {
    @TempDir
    Path carpeta;

    private String ejecutar(String... lineas) {
        BibliotecaFacade b = new BibliotecaFacade(CatalogoTestUtil.limpio(), new AlmacenamientoCsv(carpeta), new RelojSimulado(LocalDate.of(2026, 3, 2)));
        DatosDemo.cargar(b);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream salida = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        String entrada = String.join("\n", lineas) + "\n";
        new ConsolaApp(b, new ByteArrayInputStream(entrada.getBytes(StandardCharsets.UTF_8)), salida).ejecutar();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    void presta() {
        String s = ejecutar("3", "U001", "L001", "0");
        assertTrue(s.contains("Préstamo registrado. Vence el 2026-03-16"), s);
    }

    @Test
    void muestraUnMensajeClaroSiElRecursoYaEstaPrestadoYNoSeCierra() {
        String s = ejecutar("3", "U001", "L001", "3", "U004", "L001", "11", "0");
        assertTrue(s.contains("está prestado"), s);
        assertTrue(s.contains("VIGENTE"), s);
        assertTrue(s.contains("Datos guardados"), s);
    }

    @Test
    void devolverConRetrasoMuestraLaMultaYAvisaAlSiguienteDeLaFila() {
        String s = ejecutar("3", "U001", "L001", "6", "a", "U004", "L001", "10", "20", "5", "L001", "0");
        assertTrue(s.contains("[AVISO]"), s);
        assertTrue(s.contains("Multa generada: $6000"), s);
    }

    @Test
    void rechazaOpcionesYNumerosInvalidosSinCerrarse() {
        String s = ejecutar("99", "10", "abc", "0");
        assertTrue(s.contains("Opción no válida"), s);
        assertTrue(s.contains("no es un número válido"), s);
    }

    @Test
    void siTerminaLaEntradaGuardaYSale() {
        String s = ejecutar();
        assertTrue(s.contains("Datos guardados"), s);
    }
}
