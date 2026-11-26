package biblioteca.modelo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Pruebas del patrón Strategy, aplicación a perfiles de usuario (RF-04, RF-05). */
class PerfilUsuarioTest {

    @Test
    void cadaPerfilTieneSusLimites() {
        assertEquals(3, new PerfilEstudiante().limitePrestamos());
        assertEquals(6, new PerfilDocente().limitePrestamos());
        assertEquals(1, new PerfilExterno().limitePrestamos());
        assertEquals(7, new PerfilDocente().plazoExtraDias());
    }

    @Test
    void elExternoNoPuedeLlevarEquipos() {
        assertFalse(new PerfilExterno().permite(TipoRecurso.EQUIPO));
        assertTrue(new PerfilExterno().permite(TipoRecurso.LIBRO));
        assertTrue(new PerfilDocente().permite(TipoRecurso.EQUIPO));
    }

    @Test
    void elUsuarioDelegaEnSuPerfilYSePuedeCambiar() {
        Usuario u = new Usuario("U1", "Ana", new PerfilEstudiante());
        assertEquals(3, u.limitePrestamos());
        u.setPerfil(new PerfilDocente());
        assertEquals(6, u.limitePrestamos());
        assertEquals(7, u.plazoExtraDias());
    }

    @Test
    void elRegistroEncuentraPerfilesPorNombre() {
        assertInstanceOf(PerfilDocente.class, RegistroPerfiles.de("docente"));
        assertThrows(BibliotecaException.class, () -> RegistroPerfiles.de("INVENTADO"));
    }

    @Test
    void elUsuarioExigeIdYNombre() {
        assertThrows(BibliotecaException.class, () -> new Usuario("", "Ana", new PerfilEstudiante()));
        assertThrows(BibliotecaException.class, () -> new Usuario("U1", " ", new PerfilEstudiante()));
    }
}
