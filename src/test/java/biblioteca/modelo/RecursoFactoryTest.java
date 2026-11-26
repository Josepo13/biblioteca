package biblioteca.modelo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Pruebas del patrón Factory Method (RF-01, RF-06, RNF-02). */
class RecursoFactoryTest {
    private Catalogo catalogo;

    @BeforeEach
    void preparar() {
        catalogo = CatalogoTestUtil.limpio();
    }

    private static DatosRecurso datos(String codigo) {
        return new DatosRecurso(codigo, "Titulo " + codigo, "Autor", "Cat", "Detalle");
    }

    @Test
    void cadaFabricaCreaSuTipoDeRecurso() {
        assertInstanceOf(Libro.class, new LibroFactory().crear(datos("1")));
        assertInstanceOf(Revista.class, new RevistaFactory().crear(datos("2")));
        assertInstanceOf(Equipo.class, new EquipoFactory().crear(datos("3")));
    }

    @Test
    void cadaTipoTieneSuPlazoYSusRenovaciones() {
        Recurso libro = new LibroFactory().crear(datos("1"));
        Recurso revista = new RevistaFactory().crear(datos("2"));
        Recurso equipo = new EquipoFactory().crear(datos("3"));
        assertEquals(14, libro.plazoPrestamoDias());
        assertEquals(2, libro.maxRenovaciones());
        assertEquals(7, revista.plazoPrestamoDias());
        assertEquals(1, revista.maxRenovaciones());
        assertEquals(3, equipo.plazoPrestamoDias());
        assertEquals(1, equipo.maxRenovaciones());
    }

    @Test
    void registrarCreaYAgregaAlCatalogo() {
        Recurso r = new LibroFactory().registrar(datos("L9"), catalogo);
        assertSame(r, catalogo.obtener("L9"));
    }

    @Test
    void registrarRechazaDatosIncompletosYCodigosRepetidos() {
        LibroFactory f = new LibroFactory();
        assertThrows(BibliotecaException.class, () -> f.registrar(new DatosRecurso(" ", "T", "", "", ""), catalogo));
        assertThrows(BibliotecaException.class, () -> f.registrar(new DatosRecurso("X", "", "", "", ""), catalogo));
        f.registrar(datos("L1"), catalogo);
        assertThrows(BibliotecaException.class, () -> f.registrar(datos("L1"), catalogo));
    }

    @Test
    void elRegistroEntregaLaFabricaDeCadaTipoSinCondicionales() {
        assertInstanceOf(LibroFactory.class, RegistroFabricas.fabricaDe(TipoRecurso.LIBRO));
        assertInstanceOf(RevistaFactory.class, RegistroFabricas.fabricaDe(TipoRecurso.de("revista")));
        assertThrows(BibliotecaException.class, () -> RegistroFabricas.fabricaDe(TipoRecurso.de("DRON")));
    }
}
