package biblioteca.avisos;

import biblioteca.modelo.Recurso;
import biblioteca.modelo.Usuario;
import java.time.LocalDate;

/** Evento que recibe cada observador cuando un recurso queda disponible para el primero de la fila. */
public record EventoDisponibilidad(Recurso recurso, Usuario usuario, LocalDate fecha, LocalDate reservadoHasta) {

    public String mensaje() {
        return "Aviso para " + usuario.getNombre() + ": el recurso «" + recurso.getTitulo() + "» ("
                + recurso.getCodigo() + ") ya está disponible. Está reservado para usted hasta el " + reservadoHasta + ".";
    }
}
