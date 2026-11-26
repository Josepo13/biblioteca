package biblioteca.modelo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Pruebas del patrón Singleton (RF-03, RNF-03). */
class CatalogoTest {
    private Catalogo catalogo;

    @BeforeEach
    void preparar() {
        catalogo = CatalogoTestUtil.limpio();
    }

    @Test
    void getInstanceSiempreDevuelveLaMismaInstancia() {
        assertSame(Catalogo.getInstance(), Catalogo.getInstance());
    }

    @Test
    void doblesDeLaMismaInstanciaVenLosMismosCambios() {
        Catalogo a = Catalogo.getInstance();
        Catalogo b = Catalogo.getInstance();
        a.agregar(new Libro(new DatosRecurso("L1", "Clean Code", "Martin", "Programación", "PH")));
        assertNotNull(b.obtener("L1"));
        assertEquals(1, b.tamano());
    }

    @Test
    void elConstructorNoEsPublico() {
        assertEquals(0, Catalogo.class.getConstructors().length);
    }

    @Test
    void noPermiteCodigosRepetidos() {
        catalogo.agregar(new Libro(new DatosRecurso("L1", "A", "x", "y", "z")));
        BibliotecaException e = assertThrows(BibliotecaException.class,
                () -> catalogo.agregar(new Revista(new DatosRecurso("L1", "B", "x", "y", "z"))));
        assertTrue(e.getMessage().contains("L1"));
    }

    @Test
    void buscaPorTituloAutorYCategoriaSinDistinguirMayusculas() {
        catalogo.agregar(new Libro(new DatosRecurso("L1", "Clean Code", "Robert Martin", "Programación", "PH")));
        catalogo.agregar(new Libro(new DatosRecurso("L2", "Cien años de soledad", "García Márquez", "Novela", "S")));
        assertEquals(List.of("L1"), codigos(catalogo.buscar("clean")));
        assertEquals(List.of("L2"), codigos(catalogo.buscar("MÁRQUEZ")));
        assertEquals(List.of("L1"), codigos(catalogo.buscar("programación")));
        assertEquals(2, catalogo.buscar("").size());
    }

    @Test
    void obtenerObligatorioFallaSiNoExiste() {
        assertThrows(BibliotecaException.class, () -> catalogo.obtenerObligatorio("NOEXISTE"));
    }

    private static List<String> codigos(List<Recurso> recursos) {
        return recursos.stream().map(Recurso::getCodigo).toList();
    }
}
