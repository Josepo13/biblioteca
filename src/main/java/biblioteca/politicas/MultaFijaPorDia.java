package biblioteca.politicas;

public class MultaFijaPorDia implements PoliticaMulta {
    private final int tarifaDia;

    public MultaFijaPorDia(int tarifaDia) { this.tarifaDia = tarifaDia; }
    public MultaFijaPorDia() { this(1000); }

    @Override public String nombre() { return "FIJA"; }
    @Override public int calcular(int diasRetraso) { return Math.max(0, diasRetraso) * tarifaDia; }
}
