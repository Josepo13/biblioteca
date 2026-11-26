package biblioteca.politicas;

public class MultaConTope implements PoliticaMulta {
    private final int tarifaDia;
    private final int tope;

    public MultaConTope(int tarifaDia, int tope) {
        this.tarifaDia = tarifaDia;
        this.tope = tope;
    }

    public MultaConTope() { this(1000, 10000); }

    @Override public String nombre() { return "TOPE"; }
    @Override public int calcular(int diasRetraso) { return Math.min(Math.max(0, diasRetraso) * tarifaDia, tope); }
}
