package biblioteca.politicas;

/** Días 1 a 3 a 500 pesos, días 4 a 7 a 1000 y desde el día 8 a 2000 pesos por día. */
public class MultaProgresiva implements PoliticaMulta {
    @Override public String nombre() { return "PROGRESIVA"; }

    @Override
    public int calcular(int diasRetraso) {
        int total = 0;
        for (int dia = 1; dia <= diasRetraso; dia++) {
            total += dia <= 3 ? 500 : dia <= 7 ? 1000 : 2000;
        }
        return total;
    }
}
