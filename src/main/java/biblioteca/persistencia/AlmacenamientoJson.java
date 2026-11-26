package biblioteca.persistencia;

import biblioteca.modelo.BibliotecaException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Guarda todo el estado en un único archivo JSON (RF-20). */
public class AlmacenamientoJson implements Almacenamiento {
    private final Path archivo;

    public AlmacenamientoJson(Path archivo) {
        this.archivo = archivo;
    }

    @Override
    public void guardar(DatosBiblioteca datos) {
        try {
            if (archivo.getParent() != null) Files.createDirectories(archivo.getParent());
            Files.writeString(archivo, MiniJson.escribir(MapeadorDatos.aTablas(datos)), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new BibliotecaException("No se pudieron guardar los datos: " + ex.getMessage());
        }
    }

    @Override
    public DatosBiblioteca cargar() {
        if (!Files.exists(archivo)) return new DatosBiblioteca();
        try {
            return MapeadorDatos.desdeTablas(MiniJson.leer(Files.readString(archivo, StandardCharsets.UTF_8)));
        } catch (IOException ex) {
            throw new BibliotecaException("No se pudieron cargar los datos: " + ex.getMessage());
        }
    }
}
