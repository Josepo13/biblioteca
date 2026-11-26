package biblioteca.servicios;

import biblioteca.avisos.EventoDisponibilidad;
import biblioteca.avisos.ListaEspera;
import biblioteca.modelo.BibliotecaException;
import biblioteca.modelo.Catalogo;
import biblioteca.modelo.Multa;
import biblioteca.modelo.Prestamo;
import biblioteca.modelo.Recurso;
import biblioteca.modelo.Usuario;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Flujo principal: prestar, renovar y devolver (RF-07 a RF-10, RF-13 a RF-15). */
public class ServicioPrestamos {
    /** Días que se le guarda el recurso al primer usuario de la lista de espera. */
    public static final int DIAS_RESERVA = 2;

    private final Catalogo catalogo;
    private final ListaEspera espera;
    private final ServicioMultas multas;
    private final Reloj reloj;
    private final List<Prestamo> prestamos = new ArrayList<>();
    private int siguienteId = 1;

    public ServicioPrestamos(Catalogo catalogo, ListaEspera espera, ServicioMultas multas, Reloj reloj) {
        this.catalogo = catalogo;
        this.espera = espera;
        this.multas = multas;
        this.reloj = reloj;
    }

    public Prestamo prestar(Usuario usuario, String codigoRecurso) {
        Recurso recurso = catalogo.obtenerObligatorio(codigoRecurso);
        LocalDate hoy = reloj.hoy();
        liberarReservaVencida(recurso, hoy);
        if (!usuario.puedeLlevar(recurso.tipo())) {
            throw new BibliotecaException("Un usuario " + usuario.getPerfil().nombre() + " no puede llevar recursos de tipo " + recurso.tipo());
        }
        if (!recurso.isDisponible()) {
            throw new BibliotecaException("El recurso " + recurso.getCodigo() + " está prestado. Puede ponerse en la lista de espera.");
        }
        if (recurso.getReservadoPara() != null && !recurso.getReservadoPara().equals(usuario.getId())) {
            throw new BibliotecaException("El recurso " + recurso.getCodigo() + " está reservado para otro usuario hasta el " + recurso.getReservadoHasta());
        }
        if (vigentesDe(usuario.getId()).size() >= usuario.limitePrestamos()) {
            throw new BibliotecaException("El usuario " + usuario.getId() + " alcanzó su límite de " + usuario.limitePrestamos() + " préstamos simultáneos");
        }
        if (!multas.pendientesDe(usuario.getId()).isEmpty()) {
            throw new BibliotecaException("El usuario " + usuario.getId() + " tiene multas pendientes");
        }
        recurso.liberarReserva();
        recurso.setDisponible(false);
        espera.quitar(recurso.getCodigo(), usuario);
        int plazo = recurso.plazoPrestamoDias() + usuario.plazoExtraDias();
        Prestamo p = new Prestamo(siguienteId++, usuario, recurso, hoy, hoy.plusDays(plazo));
        prestamos.add(p);
        return p;
    }

    public Prestamo renovar(String codigoRecurso) {
        Prestamo p = vigenteDe(codigoRecurso);
        Recurso r = p.getRecurso();
        LocalDate hoy = reloj.hoy();
        if (p.diasRetraso(hoy) > 0) {
            throw new BibliotecaException("No se puede renovar un préstamo vencido. Devuélvalo primero.");
        }
        if (p.getRenovaciones() >= r.maxRenovaciones()) {
            throw new BibliotecaException("El recurso " + r.getCodigo() + " ya alcanzó su máximo de " + r.maxRenovaciones() + " renovaciones");
        }
        if (espera.hayEsperando(r.getCodigo())) {
            throw new BibliotecaException("No se puede renovar: hay usuarios esperando el recurso " + r.getCodigo());
        }
        p.renovar(r.plazoPrestamoDias() + p.getUsuario().plazoExtraDias());
        return p;
    }

    public ResultadoDevolucion devolver(String codigoRecurso) {
        Prestamo p = vigenteDe(codigoRecurso);
        Recurso r = p.getRecurso();
        LocalDate hoy = reloj.hoy();
        p.cerrar(hoy);
        r.setDisponible(true);
        Multa multa = null;
        int dias = p.diasRetraso(hoy);
        if (dias > 0) {
            multa = multas.registrar(p.getUsuario(), r.getCodigo(), dias, hoy);
        }
        Usuario avisado = reservarYAvisar(r, hoy);
        return new ResultadoDevolucion(p, multa, avisado);
    }

    public void ponerEnEspera(Usuario usuario, String codigoRecurso) {
        Recurso r = catalogo.obtenerObligatorio(codigoRecurso);
        liberarReservaVencida(r, reloj.hoy());
        boolean puedePrestarseYa = r.isDisponible() && r.getReservadoPara() == null;
        if (puedePrestarseYa) {
            throw new BibliotecaException("El recurso " + r.getCodigo() + " está disponible, puede prestarlo directamente");
        }
        Prestamo vigente = vigenteOpcional(codigoRecurso);
        if (vigente != null && vigente.getUsuario().getId().equals(usuario.getId())) {
            throw new BibliotecaException("El usuario ya tiene prestado este recurso");
        }
        espera.agregar(codigoRecurso, usuario);
    }

    public boolean salirDeEspera(Usuario usuario, String codigoRecurso) {
        return espera.quitar(codigoRecurso, usuario);
    }

    public List<Prestamo> vigentes() {
        List<Prestamo> r = new ArrayList<>();
        for (Prestamo p : prestamos) if (p.isVigente()) r.add(p);
        return r;
    }

    public List<Prestamo> vigentesDe(String usuarioId) {
        List<Prestamo> r = new ArrayList<>();
        for (Prestamo p : prestamos) if (p.isVigente() && p.getUsuario().getId().equals(usuarioId)) r.add(p);
        return r;
    }

    public List<Prestamo> historialDeUsuario(String usuarioId) {
        List<Prestamo> r = new ArrayList<>();
        for (Prestamo p : prestamos) if (p.getUsuario().getId().equals(usuarioId)) r.add(p);
        return r;
    }

    public List<Prestamo> historialDeRecurso(String codigoRecurso) {
        List<Prestamo> r = new ArrayList<>();
        for (Prestamo p : prestamos) if (p.getRecurso().getCodigo().equals(codigoRecurso)) r.add(p);
        return r;
    }

    public List<Prestamo> todos() { return new ArrayList<>(prestamos); }

    private Prestamo vigenteOpcional(String codigoRecurso) {
        for (Prestamo p : prestamos) {
            if (p.isVigente() && p.getRecurso().getCodigo().equals(codigoRecurso)) return p;
        }
        return null;
    }

    private Prestamo vigenteDe(String codigoRecurso) {
        catalogo.obtenerObligatorio(codigoRecurso);
        Prestamo p = vigenteOpcional(codigoRecurso);
        if (p == null) throw new BibliotecaException("El recurso " + codigoRecurso + " no tiene un préstamo vigente");
        return p;
    }

    /** Si el primer usuario de la fila no recogió el recurso a tiempo, se libera y pasa al siguiente. */
    private void liberarReservaVencida(Recurso r, LocalDate hoy) {
        if (r.getReservadoPara() != null && hoy.isAfter(r.getReservadoHasta())) {
            r.liberarReserva();
            reservarYAvisar(r, hoy);
        }
    }

    /** Reserva el recurso para el primero de la lista de espera y avisa a los observadores (RF-14). */
    private Usuario reservarYAvisar(Recurso r, LocalDate hoy) {
        Usuario siguiente = espera.siguiente(r.getCodigo());
        if (siguiente == null) return null;
        LocalDate hasta = hoy.plusDays(DIAS_RESERVA);
        r.reservar(siguiente.getId(), hasta);
        espera.notificar(new EventoDisponibilidad(r, siguiente, hoy, hasta));
        return siguiente;
    }

    void restaurar(List<Prestamo> cargados) {
        prestamos.clear();
        prestamos.addAll(cargados);
        siguienteId = cargados.stream().mapToInt(Prestamo::getId).max().orElse(0) + 1;
    }
}
