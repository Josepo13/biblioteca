package biblioteca.modelo;

/** Datos de entrada para crear un recurso. {@code detalle} es la editorial, la edición o la marca según el tipo. */
public record DatosRecurso(String codigo, String titulo, String autor, String categoria, String detalle) {
}
