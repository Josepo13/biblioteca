package biblioteca.modelo;

public class PerfilEstudiante implements PerfilUsuario {
    @Override public String nombre() { return "ESTUDIANTE"; }
    @Override public int limitePrestamos() { return 3; }
    @Override public int plazoExtraDias() { return 0; }
    @Override public boolean permite(TipoRecurso tipo) { return true; }
}
