package biblioteca.modelo;

public class PerfilExterno implements PerfilUsuario {
    @Override public String nombre() { return "EXTERNO"; }
    @Override public int limitePrestamos() { return 1; }
    @Override public int plazoExtraDias() { return 0; }
    @Override public boolean permite(TipoRecurso tipo) { return !TipoRecurso.EQUIPO.equals(tipo); }
}
