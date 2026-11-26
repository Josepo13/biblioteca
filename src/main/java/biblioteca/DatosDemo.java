package biblioteca;

import biblioteca.modelo.DatosRecurso;
import biblioteca.servicios.BibliotecaFacade;

/** Datos de ejemplo para probar y demostrar el sistema (opción --demo). */
public final class DatosDemo {
    private DatosDemo() {
    }

    public static void cargar(BibliotecaFacade b) {
        b.registrarRecurso("LIBRO", new DatosRecurso("L001", "Clean Code", "Robert C. Martin", "Programación", "Prentice Hall"));
        b.registrarRecurso("LIBRO", new DatosRecurso("L002", "Design Patterns", "Gamma et al.", "Programación", "Addison-Wesley"));
        b.registrarRecurso("LIBRO", new DatosRecurso("L003", "Cien años de soledad", "Gabriel García Márquez", "Novela", "Sudamericana"));
        b.registrarRecurso("REVISTA", new DatosRecurso("R001", "Revista de Ingeniería", "Varios", "Ingeniería", "Edición 45"));
        b.registrarRecurso("EQUIPO", new DatosRecurso("E001", "Portátil Lenovo", "Biblioteca", "Cómputo", "Lenovo"));
        b.registrarRecurso("EQUIPO", new DatosRecurso("E002", "Cámara Canon", "Biblioteca", "Audiovisual", "Canon"));
        b.registrarUsuario("U001", "Ana Ruiz", "ESTUDIANTE");
        b.registrarUsuario("U002", "Luis Pérez", "DOCENTE");
        b.registrarUsuario("U003", "Marta Gil", "EXTERNO");
        b.registrarUsuario("U004", "Carlos Soto", "ESTUDIANTE");
    }
}
