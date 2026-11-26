package biblioteca.modelo;

/** Ayuda para las pruebas: entrega el catálogo único ya vaciado (usa el método de paquete reiniciar()). */
public final class CatalogoTestUtil {
    private CatalogoTestUtil() {
    }

    public static Catalogo limpio() {
        Catalogo c = Catalogo.getInstance();
        c.reiniciar();
        return c;
    }
}
