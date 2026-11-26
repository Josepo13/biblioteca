package biblioteca.servicios;

import biblioteca.modelo.Multa;
import biblioteca.modelo.Prestamo;
import biblioteca.modelo.Usuario;

/** Resultado de devolver un recurso: la multa (si hubo retraso) y el usuario avisado (si había lista de espera). */
public record ResultadoDevolucion(Prestamo prestamo, Multa multa, Usuario avisado) {
    public boolean hayMulta() { return multa != null; }
    public boolean huboAviso() { return avisado != null; }
}
