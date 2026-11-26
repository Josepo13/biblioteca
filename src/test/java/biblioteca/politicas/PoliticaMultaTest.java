package biblioteca.politicas;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Pruebas del patrón Strategy, aplicación a multas (RF-10, RF-11). */
class PoliticaMultaTest {

    @Test
    void tarifaFijaPorDia() {
        PoliticaMulta p = new MultaFijaPorDia(1000);
        assertEquals(0, p.calcular(0));
        assertEquals(1000, p.calcular(1));
        assertEquals(5000, p.calcular(5));
    }

    @Test
    void tarifaProgresivaSubeConLosDias() {
        PoliticaMulta p = new MultaProgresiva();
        assertEquals(1500, p.calcular(3));
        assertEquals(2500, p.calcular(4));
        assertEquals(5500, p.calcular(7));
        assertEquals(7500, p.calcular(8));
    }

    @Test
    void tarifaConTopeNoPasaDelMaximo() {
        PoliticaMulta p = new MultaConTope(1000, 10000);
        assertEquals(4000, p.calcular(4));
        assertEquals(10000, p.calcular(10));
        assertEquals(10000, p.calcular(50));
    }

    @Test
    void todasSonIntercambiablesYDevuelvenCeroSinRetraso() {
        for (PoliticaMulta p : new PoliticaMulta[]{new MultaFijaPorDia(), new MultaProgresiva(), new MultaConTope()}) {
            assertEquals(0, p.calcular(0), p.nombre());
            assertFalse(p.nombre().isBlank());
        }
    }
}
