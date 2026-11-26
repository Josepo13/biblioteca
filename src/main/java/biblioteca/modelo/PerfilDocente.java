package biblioteca.modelo;

public class PerfilDocente implements PerfilUsuario {
    @Override public String nombre() { return "DOCENTE"; }
    @Override public int limitePrestamos() { return 6; }
    @Override public int plazoExtraDias() { return 7; }
    @Override public boolean permite(TipoRecurso tipo) { return true; }
}
