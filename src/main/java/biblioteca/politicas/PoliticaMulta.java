package biblioteca.politicas;

/** Patrón Strategy, rol Strategy (aplicación 1): cómo se calcula la multa por retraso (RF-10, RF-11). */
public interface PoliticaMulta {
    String nombre();

    /** Monto de la multa en pesos para los días de retraso dados. */
    int calcular(int diasRetraso);
}
