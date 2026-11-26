package biblioteca;

import biblioteca.avisos.AvisoArchivo;
import biblioteca.consola.ConsolaApp;
import biblioteca.gui.VentanaPrincipal;
import biblioteca.modelo.BibliotecaException;
import biblioteca.modelo.Catalogo;
import biblioteca.persistencia.Almacenamiento;
import biblioteca.persistencia.AlmacenamientoCsv;
import biblioteca.persistencia.AlmacenamientoJson;
import biblioteca.servicios.BibliotecaFacade;
import biblioteca.servicios.RelojSimulado;
import java.nio.file.Path;
import java.time.LocalDate;
import javax.swing.SwingUtilities;

/**
 * Punto de entrada. Arma los objetos, elige el almacenamiento y registra los observadores.
 * Uso: java -cp ... biblioteca.Main [consola|gui] [--json] [--demo]
 */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        boolean gui = false;
        boolean json = false;
        boolean demo = false;
        for (String a : args) {
            if (a.equalsIgnoreCase("gui")) gui = true;
            else if (a.equalsIgnoreCase("--json")) json = true;
            else if (a.equalsIgnoreCase("--demo")) demo = true;
        }
        Path carpeta = Path.of(System.getProperty("biblioteca.datos", "datos"));
        Almacenamiento almacenamiento = json
                ? new AlmacenamientoJson(carpeta.resolve("biblioteca.json"))
                : new AlmacenamientoCsv(carpeta);
        BibliotecaFacade biblioteca = new BibliotecaFacade(Catalogo.getInstance(), almacenamiento, new RelojSimulado(LocalDate.now()));
        biblioteca.registrarAviso(new AvisoArchivo(carpeta.resolve("avisos.log")));
        try {
            biblioteca.cargar();
            if (demo && biblioteca.listarRecursos().isEmpty()) {
                DatosDemo.cargar(biblioteca);
            }
        } catch (BibliotecaException e) {
            System.err.println("No se pudieron cargar los datos guardados: " + e.getMessage());
            return;
        }
        if (gui) {
            SwingUtilities.invokeLater(() -> new VentanaPrincipal(biblioteca).setVisible(true));
        } else {
            new ConsolaApp(biblioteca, System.in, System.out).ejecutar();
        }
    }
}
