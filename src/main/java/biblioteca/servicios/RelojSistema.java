package biblioteca.servicios;

import java.time.LocalDate;

public class RelojSistema implements Reloj {
    @Override public LocalDate hoy() { return LocalDate.now(); }
}
