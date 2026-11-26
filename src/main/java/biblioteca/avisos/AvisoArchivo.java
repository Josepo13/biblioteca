package biblioteca.avisos;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

/** ConcreteObserver: registra cada aviso en un archivo de texto (RF-16). */
public class AvisoArchivo implements AvisoObserver {
    private final Path archivo;

    public AvisoArchivo(Path archivo) {
        this.archivo = archivo;
    }

    @Override
    public void actualizar(EventoDisponibilidad evento) {
        try {
            if (archivo.getParent() != null) Files.createDirectories(archivo.getParent());
            String linea = LocalDateTime.now() + " | " + evento.mensaje() + System.lineSeparator();
            Files.writeString(archivo, linea, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo escribir el registro de avisos: " + e.getMessage(), e);
        }
    }
}
